
import { useState } from 'react'
import { apiPost } from '../services/api'

export default function AskMatch({ matchId, user, onLogin }) {
    const [question, setQuestion] = useState('')
    const [answer, setAnswer] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    async function handleSubmit(event) {
        event.preventDefault()

        if (!user) {
            onLogin?.()
            return
        }

        const trimmedQuestion = question.trim()
        if (!trimmedQuestion || loading) return

        setLoading(true)
        setError('')
        setAnswer('')

        try {
            const result = await apiPost(`/matches/${matchId}/ask`, {
                question: trimmedQuestion,
            })

            setAnswer(result.answer || 'No answer was returned.')
        } catch (err) {
            setError(err.message || 'Unable to get an AI response.')
        } finally {
            setLoading(false)
        }
    }

    return (
        <section className="ask-section">
            <div className="section-heading">
                <div>
                    <span className="eyebrow">POWERED BY AI</span>
                    <h2>
                        Ask <span className="accent">Match</span>
                    </h2>
                </div>
                <span className="section-tag">AI ASSISTANT</span>
            </div>

            <div className="ask-card">
                <p className="ask-description">
                    Have a question about the game? Ask our AI assistant.
                </p>

                <form onSubmit={handleSubmit} className="ask-form">
                    <input
                        value={question}
                        onChange={(event) => setQuestion(event.target.value)}
                        placeholder="e.g. How many runs have been scored?"
                        maxLength={500}
                        aria-label="Ask a question about the match"
                        disabled={loading}
                    />

                    <button type="submit" disabled={loading || !question.trim()}>
                        {loading ? 'Thinking...' : 'Ask AI'}
                    </button>
                </form>

                {!user && (
                    <p className="ask-hint">
                        Sign in to ask questions about the match.
                    </p>
                )}

                {loading && (
                    <div className="ask-loading">
                        Analyzing live match data...
                    </div>
                )}

                {error && (
                    <div className="ask-error" role="alert">
                        {error}
                    </div>
                )}

                {answer && (
                    <div className="ask-answer" aria-live="polite">
                        <span className="ask-answer-label">AI RESPONSE</span>
                        <p>{answer}</p>
                    </div>
                )}
            </div>
        </section>
    )
}
