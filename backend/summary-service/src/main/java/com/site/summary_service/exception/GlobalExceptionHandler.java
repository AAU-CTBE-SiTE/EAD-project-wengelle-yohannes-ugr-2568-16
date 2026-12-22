package com.site.summary_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // @Valid failed: return 400 with a message per field
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Validation failed");
        problem.setTitle("Invalid request");
        problem.setProperty("errors", errors);
        return problem;
    }

    // Our own errors (404, 400, 503 ...)
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleStatus(ResponseStatusException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatusCode(), ex.getReason());
        problem.setTitle(HttpStatus.valueOf(ex.getStatusCode().value()).getReasonPhrase());
        return problem;
    }

    // Another service (Expense, Budget, Category) timed out, is down,
    // or returned an error: answer 503 instead of a 500 crash
    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleDownstreamFailure(RestClientException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "A required service is not responding. Please try again later.");
        problem.setTitle("Service Unavailable");
        return problem;
    }
    // The load balancer found no running instance of a service (it's stopped or
    // not registered in Eureka yet): also a "service unavailable" situation
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleNoInstances(IllegalStateException ex) {
        if (ex.getMessage() != null && ex.getMessage().startsWith("No instances available")) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "A required service is not running. Please try again later.");
            problem.setTitle("Service Unavailable");
            return problem;
        }
        // Any other IllegalStateException is a real bug: generic 500, no internal details
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong.");
        problem.setTitle("Internal Server Error");
        return problem;
    }
}