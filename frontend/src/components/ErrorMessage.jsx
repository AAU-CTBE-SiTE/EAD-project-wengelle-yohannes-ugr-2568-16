// Shows an ApiError: the main message, plus field messages from validation (400)
export default function ErrorMessage({ error }) {
    if (!error) return null

    const fieldMessages = Object.values(error.fieldErrors || {})

    return (
        <div className="error">
            <div>{error.message}</div>
            {fieldMessages.length > 0 && (
                <ul className="error-list">
                    {fieldMessages.map((msg) => (
                        <li key={msg}>{msg}</li>
                    ))}
                </ul>
            )}
        </div>
    )
}