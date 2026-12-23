package com.site.ai_service.service;

import com.site.ai_service.client.FinanceClient;
import com.site.ai_service.client.FinanceData;
import com.site.ai_service.dto.ResultTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Comparator;

@Component
public class FinanceTools {

    private static final Logger log = LoggerFactory.getLogger(FinanceTools.class);
    private static final Set<String> STATUSES = Set.of("UPCOMING", "DUE", "OVERDUE", "PAID", "CANCELLED");
    private static final Set<String> OPEN_STATUSES = Set.of("UPCOMING", "DUE", "OVERDUE");

    private final FinanceClient client;
    private final ToolCallRecorder recorder;

    public FinanceTools(FinanceClient client, ToolCallRecorder recorder) {
        this.client = client;
        this.recorder = recorder;
    }

    // ----- What the model sees: simple, readable results -----

    public record BillInfo(Long id, String name, BigDecimal amount, LocalDate dueDate,
                           long daysUntilDue, String status, String category, String repeats) {}

    public record ExpenseInfo(String description, BigDecimal amount, LocalDate date, String category) {}

    public record CategoryLine(String category, String spent, String budget, String status) {}

    public record BudgetReport(int month, int year, String totalSpent, String totalBudget,
                               String overall, String spentWithoutBudget,
                               List<CategoryLine> categories) {}

    // ----- The tools -----

    @Tool(description = """
            Get the user's bills. Use this for questions about bills, payments due,
            overdue bills or upcoming payments. Returns name, amount, due date,
            days until due (negative = late) and status.
            """)
    public List<BillInfo> getBills(
            @ToolParam(description = """
                    Optional status filter: UPCOMING, DUE, OVERDUE, PAID or CANCELLED.
                    Leave empty to get all bills that still need paying.
                    """, required = false) String status) {

        String filter = normaliseStatus(status);
        record("getBills(" + (filter == null ? "open" : filter) + ")");

        Map<Long, String> names = categoryNames();
        LocalDate today = LocalDate.now();

        // Ask for each open status separately, so paid bills can't crowd them out
        List<FinanceData.Bill> found = filter != null
                ? client.getBills(filter).content()
                : OPEN_STATUSES.stream()
                .flatMap(s -> client.getBills(s).content().stream())
                .sorted(Comparator.comparing(FinanceData.Bill::dueDate))
                .toList();

        List<BillInfo> bills = found.stream()
                .map(b -> new BillInfo(
                        b.id(), b.name(), b.amount(), b.dueDate(),
                        ChronoUnit.DAYS.between(today, b.dueDate()),
                        b.status(),
                        names.getOrDefault(b.categoryId(), "Unknown"),
                        "NONE".equals(b.recurrence()) ? "one-time" : b.recurrence().toLowerCase()))
                .toList();
        recorder.addTable(new ResultTable("Bills",
                List.of("Bill", "Amount", "Due date", "Status"),
                bills.stream().map(b -> new ResultTable.Row(
                        List.of(b.name(), money(b.amount()), String.valueOf(b.dueDate()), b.status()),
                        "/bills/" + b.id())).toList()));

        return bills;
    }

    @Tool(description = """
            Get spending compared with the budget, per category, for one month of
            the current year. Use this for questions about budgets, overspending,
            or how much is left to spend. Each category already has a status:
            repeat it exactly and do not work it out yourself. NO BUDGET SET does
            not mean over budget.
            """)
    public BudgetReport getBudgetStatus(
            @ToolParam(description = "Month number from 1 to 12. Use the current month for 'this month'.")
            Integer month) {

        int m = (month == null || month < 1 || month > 12) ? LocalDate.now().getMonthValue() : month;
        record("getBudgetStatus(" + m + ")");
        FinanceData.BudgetStatus data = client.getBudgetStatus(m);

        List<CategoryLine> lines = data.categories().stream()
                .map(this::toLine)
                .toList();

        BigDecimal unbudgeted = data.categories().stream()
                .filter(c -> !hasBudget(c))
                .map(c -> c.spent() == null ? BigDecimal.ZERO : c.spent())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        recorder.addTable(new ResultTable("Budget",
                List.of("Category", "Spent", "Budget", "Status"),
                lines.stream().map(l -> new ResultTable.Row(
                        List.of(String.valueOf(l.category()), l.spent(), l.budget(), l.status()),
                        "/budgets")).toList()));

        return new BudgetReport(data.month(), data.year(),
                money(data.totalSpent()), money(data.totalBudget()),
                difference(data.totalBudget(), data.totalSpent()),
                money(unbudgeted), lines);
    }

    @Tool(description = "Get the user's 5 most recent expenses, newest first.")
    public List<ExpenseInfo> getRecentExpenses() {
        record("getRecentExpenses()");
        Map<Long, String> names = categoryNames();
        List<FinanceData.Expense> expenses = client.getRecentExpenses();

        recorder.addTable(new ResultTable("Recent expenses",
                List.of("Description", "Amount", "Date"),
                expenses.stream().map(e -> new ResultTable.Row(
                        List.of(String.valueOf(e.description()), money(e.amount()), String.valueOf(e.date())),
                        "/expenses")).toList()));

        return expenses.stream()
                .map(e -> new ExpenseInfo(e.description(), e.amount(), e.date(),
                        names.getOrDefault(e.categoryId(), "Unknown")))
                .toList();
    }

    @Tool(description = "Get the total amount the user has spent across all their expenses.")
    public BigDecimal getTotalSpent() {
        record("getTotalSpent()");
        return client.getTotalSpent();
    }

    // ----- helpers -----

    private void record(String call) {
        recorder.record(call);
        String user = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("AI tool called: {} for user {}", call, user);
    }

    private Map<Long, String> categoryNames() {
        return client.getCategories().stream()
                .collect(Collectors.toMap(FinanceData.Category::id, FinanceData.Category::name,
                        (a, b) -> a));
    }

    // Small models sometimes send "overdue", " Due " or "all": clean it up
    private String normaliseStatus(String status) {
        if (status == null || status.isBlank()) return null;
        String s = status.trim().toUpperCase(Locale.ROOT);
        // "upcoming" in everyday speech includes DUE bills: return all unpaid ones
        if (s.equals("UPCOMING")) return null;
        return STATUSES.contains(s) ? s : null;
    }

    private CategoryLine toLine(FinanceData.CategoryStatus c) {
        if (!hasBudget(c)) {
            return new CategoryLine(c.categoryName(), money(c.spent()), "none", "NO BUDGET SET");
        }
        return new CategoryLine(c.categoryName(), money(c.spent()), money(c.budget()),
                difference(c.budget(), c.spent()));
    }

    private boolean hasBudget(FinanceData.CategoryStatus c) {
        return c.budget() != null && c.budget().signum() > 0;
    }

    private String difference(BigDecimal budget, BigDecimal spent) {
        BigDecimal left = (budget == null ? BigDecimal.ZERO : budget)
                .subtract(spent == null ? BigDecimal.ZERO : spent);
        return left.signum() < 0
                ? "OVER BUDGET by " + money(left.negate())
                : "WITHIN BUDGET, " + money(left) + " left";
    }

    private String money(BigDecimal amount) {
        return String.format(Locale.US, "%,.2f ETB", amount == null ? BigDecimal.ZERO : amount);
    }
}