
import { LogIn, UserPlus, X } from 'lucide-react'
import { useState } from 'react'
import { login, signup } from '../services/api'

export default function AuthModal({ onClose, onAuthenticated }) {
    const [mode, setMode] = useState('login')
    const [name, setName] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    async function handleSubmit(event) {
        event.preventDefault()
        setError('')
        setLoading(true)

        try {
            const data = mode === 'login'
                ? await login({ email, password })
                : await signup({ name, email, password })

            onAuthenticated(data.user)
            onClose()
        } catch (err) {
            setError(err.message || 'Authentication failed')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-overlay" onClick={onClose}>
            <div
                className="auth-modal"
                onClick={(event) => event.stopPropagation()}
            >
                <button className="auth-close" onClick={onClose}>
                    <X size={20} />
                </button>

                <div className="auth-heading">
                    <div className="auth-icon">
                        {mode === 'login'
                            ? <LogIn size={23} />
                            : <UserPlus size={23} />}
                    </div>

                    <h2>{mode === 'login' ? 'Welcome back' : 'Join Krikbuzz'}</h2>
                    <p>
                        {mode === 'login'
                            ? 'Sign in to access predictions and match chat.'
                            : 'Create your fan account and join the action.'}
                    </p>
                </div>

                <form onSubmit={handleSubmit}>
                    {mode === 'signup' && (
                        <label>
                            Full name
                            <input
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                placeholder="Your name"
                                required
                            />
                        </label>
                    )}

                    <label>
                        Email address
                        <input
                            type="email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder="you@example.com"
                            required
                        />
                    </label>

                    <label>
                        Password
                        <input
                            type="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            placeholder="Enter your password"
                            minLength={6}
                            required
                        />
                    </label>

                    {error && <div className="auth-error">{error}</div>}

                    <button
                        className="auth-submit"
                        type="submit"
                        disabled={loading}
                    >
                        {loading
                            ? 'Please wait...'
                            : mode === 'login'
                                ? 'Sign in'
                                : 'Create account'}
                    </button>
                </form>

                <div className="auth-switch">
                    {mode === 'login'
                        ? "Don't have an account?"
                        : 'Already have an account?'}

                    <button
                        type="button"
                        onClick={() => {
                            setMode(mode === 'login' ? 'signup' : 'login')
                            setError('')
                        }}
                    >
                        {mode === 'login' ? 'Sign up' : 'Sign in'}
                    </button>
                </div>
            </div>
        </div>
    )
}
