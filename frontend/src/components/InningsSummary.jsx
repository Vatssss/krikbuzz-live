import { useEffect, useState } from 'react'
import { apiGet } from '../services/api'

export default function InningsSummary({ matchId }) {
  const [summary, setSummary] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function load() {
      try {
        const data = await apiGet(`/matches/${matchId}/summary`)
        if (active) {
          setSummary(data)
          setError('')
        }
      } catch (err) {
        if (active) setError(err.message || 'Unable to load innings summary.')
      }
    }

    load()
    const timer = setInterval(load, 5000)
    return () => {
      active = false
      clearInterval(timer)
    }
  }, [matchId])

  return (
    <section className="summary-section panel" aria-live="polite">
      <div className="section-heading">
        <div>
          <span className="eyebrow">MATCH INSIGHTS</span>
          <h2>Innings <span className="accent">Summary</span></h2>
        </div>
        {summary && <span className="section-tag">CYCLE {summary.matchCycle}</span>}
      </div>

      {error && <p className="summary-muted" role="alert">{error}</p>}
      {!summary && !error && <p className="summary-muted">Loading match highlights…</p>}
      {summary?.innings?.length === 0 && (
        <p className="summary-muted">Waiting for the first delivery.</p>
      )}

      <div className="summary-grid">
        {summary?.innings?.map((innings) => (
          <article className="summary-card" key={`${summary.matchCycle}-${innings.innings}`}>
            <div className="summary-card-heading">
              <div>
                <span className="eyebrow">{innings.innings === 1 ? '1ST INNINGS' : '2ND INNINGS'}</span>
                <h3>{innings.battingTeam}</h3>
              </div>
              <strong>{innings.runs}/{innings.wickets}</strong>
            </div>
            <p className="summary-muted">{innings.overs} overs · RR {Number(innings.runRate).toFixed(2)}</p>
            <ul>
              {innings.highlights.map((highlight, index) => (
                <li key={`${index}-${highlight}`}>{highlight}</li>
              ))}
            </ul>
          </article>
        ))}
      </div>
    </section>
  )
}
