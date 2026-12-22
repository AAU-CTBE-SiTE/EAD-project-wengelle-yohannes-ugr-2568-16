// A coloured label for a bill's status
export default function StatusBadge({ status }) {
    return <span className={`status status-${status}`}>{status}</span>
}