
import { useCallback, useEffect, useState } from 'react'
import { apiGet, apiPost } from '../services/api'

export default function ChatPanel({ matchId, user, onLogin }) {
    const [messages, setMessages] = useState([])
    const [text, setText] = useState('')
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    const loadMessages = useCallback(async () => {
        try {
            const data = await apiGet(`/matches/${matchId}/chat`)
            setMessages(Array.isArray(data) ? data : [])
            setError('')
        } catch (err) {
            console.error('Chat loading failed:', err)
        }
    }, [matchId])

    useEffect(() => {
        loadMessages()

        const timer = setInterval(loadMessages, 3000)
        return () => clearInterval(timer)
    }, [loadMessages])

    async function handleSubmit(event) {
        event.preventDefault()

        if (!user) {
            onLogin?.()
            return
        }

        const message = text.trim()

        if (!message || loading) return

        setLoading(true)
        setError('')

        try {
            const savedMessage = await apiPost(`/matches/${matchId}/chat`, {
                text: message,
            })

            setMessages((previous) => {
                if (previous.some((item) => item.id === savedMessage.id)) {
                    return previous
                }

                return [...previous, savedMessage].slice(-100)
            })

            setText('')
        } catch (err) {
            setError(err.message || 'Unable to send message.')
        } finally {
            setLoading(false)
        }
    }

    return (
        <section className="chat-section">
            <div className="section-heading">
                <div>
                    <span className="eyebrow">FAN ZONE</span>
                    <h2>
                        Live <span className="accent">Chat</span>
                    </h2>
                </div>

                <span className="section-tag">
                    {messages.length} MESSAGES
                </span>
            </div>

            <div className="chat-card">
                <div className="chat-messages" aria-live="polite">
                    {messages.length === 0 ? (
                        <p className="chat-empty">
                            No messages yet. Start the conversation!
                        </p>
                    ) : (
                        messages.map((message) => (
                            <div className="chat-message" key={message.id}>
                                <div className="chat-avatar">
                                    {(message.userEmail || 'F').charAt(0).toUpperCase()}
                                </div>

                                <div className="chat-message-content">
                                    <div className="chat-message-header">
                                        <strong>{message.userEmail || 'Fan'}</strong>
                                        <span>
                                            {message.createdAt
                                                ? new Date(message.createdAt).toLocaleTimeString([], {
                                                    hour: '2-digit',
                                                    minute: '2-digit',
                                                })
                                                : ''}
                                        </span>
                                    </div>

                                    <p>{message.text}</p>
                                </div>
                            </div>
                        ))
                    )}
                </div>

                {error && (
                    <p className="chat-error" role="alert">
                        {error}
                    </p>
                )}

                <form className="chat-form" onSubmit={handleSubmit}>
                    <input
                        type="text"
                        value={text}
                        onChange={(event) => setText(event.target.value)}
                        placeholder={
                            user ? 'Share your thoughts...' : 'Sign in to join the chat'
                        }
                        maxLength={500}
                        disabled={!user || loading}
                        aria-label="Chat message"
                    />

                    {!user ? (
                        <button type="button" onClick={onLogin}>
                            Sign in
                        </button>
                    ) : (
                        <button
                            type="submit"
                            disabled={loading || !text.trim()}
                        >
                            {loading ? 'Sending...' : 'Send'}
                        </button>
                    )}
                </form>

                <div className="chat-footer">
                    <span>Be respectful. Keep it about cricket.</span>
                    <span>{text.length}/500</span>
                </div>
            </div>
        </section>
    )
}
