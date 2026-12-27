
import { useEffect, useState } from 'react'
import { getLeaderboard, submitPrediction } from '../services/api'

const BUCKETS = ['0-5', '6-10', '11+']

export default function PredictionPanel({ matchId, scoreboard, user }) {
    const [innings, setInnings] = useState(1)
    const [over, setOver] = useState(0)
    const [bucket, setBucket] = useState('6-10')
    const [leaderboard, setLeaderboard] = useState([])
    const [loading, setLoading] = useState(false)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')

    useEffect(() => {
        if (!scoreboard?.innings?.length) return

        const current = scoreboard.innings[scoreboard.innings.length - 1]
        const legalBalls = Number(current.legalBalls || 0)
        const nextOver = Math.floor(legalBalls / 6) +
            (legalBalls % 6 === 0 ? 0 : 1)

        setInnings(current.innings)
        setOver(Math.min(nextOver, 19))
    }, [scoreboard])

    async function refreshLeaderboard() {
        try {
            const data = await getLeaderboard(matchId)
            setLeaderboard(
                Array.isArray(data) ? data : data.leaderboard || []
            )
        } catch (err) {
            console.error('Leaderboard fetch failed:', err)
        }
    }

    useEffect(() => {
        refreshLeaderboard()
        const timer = setInterval(refreshLeaderboard, 10000)
        return () => clearInterval(timer)
    }, [matchId])

    async function handlePrediction(event) {
        event.preventDefault()
        setError('')
        setMessage('')

        if (!user) {
            setError('Please sign in to submit a prediction.')
            return
        }

        setLoading(true)

        try {
            await submitPrediction(matchId, {
                innings: Number(innings),
                over: Number(over),
                bucket,
            })

            setMessage('Prediction submitted successfully!')
            await refreshLeaderboard()
        } catch (err) {
            setError(err.message || 'Could not submit prediction.')
        } finally {
            setLoading(false)
        }
    }

    return (
        <section className="prediction-section">
            <div className="section-heading">
                <div>
                    <span className="eyebrow">MAKE YOUR CALL</span>
                    <h2>Over <span className="accent">Prediction</span></h2>
                </div>
                <span className="section-tag">EARN POINTS</span>
            </div>

            <div className="prediction-card">
                <form onSubmit={handlePrediction}>
                    <div className="prediction-fields">
                        <label>
                            Innings
                            <select
                                value={innings}
                                onChange={(e) => setInnings(e.target.value)}
                            >
                                <option value={1}>1st Innings</option>
                                <option value={2}>2nd Innings</option>
                            </select>
                        </label>

                        <label>
                            Over
                            <select
                                value={over}
                                onChange={(e) => setOver(e.target.value)}
                            >
                                {Array.from({ length: 20 }, (_, i) => (
                                    <option key={i} value={i}>
                                        Over {i + 1}
                                    </option>
                                ))}
                            </select>
                        </label>
                    </div>

                    <p className="prediction-label">
                        How many runs will be scored in this over?
                    </p>

                    <div className="bucket-options">
                        {BUCKETS.map((option) => (
                            <button
                                key={option}
                                type="button"
                                className={`bucket-button ${bucket === option ? 'selected' : ''
                                    }`}
                                onClick={() => setBucket(option)}
                            >
                                {option}
                            </button>
                        ))}
                    </div>

                    <button
                        className="prediction-submit"
                        type="submit"
                        disabled={loading}
                    >
                        {loading ? 'Submitting...' : 'Submit prediction'}
                    </button>

                    {message && <p className="prediction-success">{message}</p>}
                    {error && <p className="prediction-error">{error}</p>}
                </form>
            </div>

            <div className="leaderboard-card">
                <div className="section-heading">
                    <div>
                        <span className="eyebrow">COMPETE WITH FANS</span>
                        <h2>Leaderboard</h2>
                    </div>
                    <span className="section-tag">TOP FANS</span>
                </div>

                {leaderboard.length === 0 ? (
                    <p className="leaderboard-empty">
                        No leaderboard entries yet. Be the first to predict!
                    </p>
                ) : (
                    <div className="leaderboard-list">
                        {leaderboard.map((entry, index) => (
                            <div className="leaderboard-row" key={entry.userId || entry.email || index}>
                                <span className="leaderboard-rank">
                                    #{entry.rank || index + 1}
                                </span>

                                <div className="leaderboard-user">
                                    <strong>
                                        {entry.name || entry.email || entry.userEmail || 'Fan'}
                                    </strong>
                                    <span>Cricket fan</span>
                                </div>

                                <strong className="leaderboard-points">
                                    {entry.points ?? entry.totalPoints ?? 0} pts
                                </strong>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </section>
    )
}
