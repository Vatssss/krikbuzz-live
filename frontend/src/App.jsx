
import { useCallback, useEffect, useState } from 'react'
import './App.css'

import AskMatch from './components/AskMatch'
import AuthModal from './components/AuthModal'
import ChatPanel from './components/ChatPanel'
import Commentary from './components/Commentary'
import Header from './components/Header'
import InningsSummary from './components/InningsSummary'
import LiveFeed from './components/LiveFeed'
import PredictionPanel from './components/PredictionPanel'
import Scoreboard from './components/Scoreboard'

import {
  connectToMatch,
  getBalls,
  getCommentary,
  getScoreboard,
  getStoredUser,
} from './services/api'

const MATCH_ID = 'demo'

export default function App() {
  const [scoreboard, setScoreboard] = useState(null)
  const [balls, setBalls] = useState([])
  const [commentaries, setCommentaries] = useState([])

  const [connection, setConnection] = useState('connecting')
  const [error, setError] = useState('')

  const [user, setUser] = useState(() => getStoredUser())
  const [showAuth, setShowAuth] = useState(false)

  const refreshScoreboard = useCallback(async () => {
    try {
      const data = await getScoreboard(MATCH_ID)
      setScoreboard(data)
      setError('')
    } catch (err) {
      setError(err.message || 'Unable to refresh scoreboard.')
    }
  }, [])

  const refreshCommentary = useCallback(async () => {
    try {
      const data = await getCommentary(MATCH_ID)
      setCommentaries(data)
    } catch (err) {
      console.error('Commentary fetch failed:', err)
    }
  }, [])

  useEffect(() => {
    let active = true
    let socket
    let scoreInterval
    let commentaryInterval

    async function initialize() {
      try {
        const [score, ballData, commentaryData] = await Promise.all([
          getScoreboard(MATCH_ID),
          getBalls(MATCH_ID, 0),
          getCommentary(MATCH_ID),
        ])

        if (!active) return

        const initialBalls = ballData.balls || []

        setScoreboard(score)
        setBalls(
          [...initialBalls].sort((a, b) => b.seq - a.seq).slice(0, 50)
        )
        setCommentaries(commentaryData)

        const lastSequence = initialBalls.reduce(
          (max, ball) => Math.max(max, Number(ball.seq)),
          0
        )

        socket = connectToMatch(
          MATCH_ID,
          lastSequence,
          (newBall) => {
            if (!active) return

            setBalls((previous) => {
              if (previous.some((ball) => ball.seq === newBall.seq)) {
                return previous
              }

              return [newBall, ...previous].slice(0, 50)
            })

            refreshScoreboard()
          },
          setConnection
        )

        scoreInterval = setInterval(refreshScoreboard, 3000)
        commentaryInterval = setInterval(refreshCommentary, 5000)
      } catch (err) {
        if (active) {
          setError(`Unable to load match: ${err.message}`)
        }
      }
    }

    initialize()

    return () => {
      active = false
      socket?.close()
      clearInterval(scoreInterval)
      clearInterval(commentaryInterval)
    }
  }, [refreshScoreboard, refreshCommentary])

  function handleAuthenticated(authenticatedUser) {
    setUser(authenticatedUser)
    setShowAuth(false)
  }

  function handleLogout() {
    import('./services/api').then(({ logout }) => {
      logout()
      setUser(null)
    })
  }

  return (
    <div className="app">
      <Header
        connection={connection}
        user={user}
        onLogin={() => setShowAuth(true)}
        onLogout={handleLogout}
      />

      <main className="dashboard">
        <section className="dashboard-intro">
          <div>
            <span className="eyebrow">THE GAME. LIVE.</span>
            <h1>
              Every ball.
              <span className="accent"> Every moment.</span>
            </h1>
            <p>
              Follow the action, get AI-powered insights, and compete with
              cricket fans.
            </p>
          </div>
        </section>

        {error && (
          <div className="error-banner" role="alert">
            {error}
          </div>
        )}

        <Scoreboard scoreboard={scoreboard} />
        <InningsSummary matchId={MATCH_ID} />

        <PredictionPanel
          matchId={MATCH_ID}
          scoreboard={scoreboard}
          user={user}
        />

        <div className="content-grid">
          <LiveFeed balls={balls} />
          <Commentary commentaries={commentaries} />
        </div>
      </main>


      <div className="tools-grid">
        <ChatPanel
          matchId={MATCH_ID}
          user={user}
          onLogin={() => setShowAuth(true)}
        />

        <AskMatch
          matchId={MATCH_ID}
          user={user}
          onLogin={() => setShowAuth(true)}
        />
      </div>

      <footer className="app-footer">
        <p>Krikbuzz Live · Built for cricket fans.</p>
      </footer>

      {showAuth && (
        <AuthModal
          onClose={() => setShowAuth(false)}
          onAuthenticated={handleAuthenticated}
        />
      )}
    </div>
  )
}
