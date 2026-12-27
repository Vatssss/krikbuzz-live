import { Activity, CircleDot, Zap } from 'lucide-react'

export default function LiveFeed({ balls }) {
    return (
        <section className="panel">
            <div className="section-heading">
                <div>
                    <span className="eyebrow">BALL BY BALL</span>
                    <h2>Live feed</h2>
                </div>
                <Activity size={19} className="muted" />
            </div>

            {balls.length === 0 ? (
                <p className="empty">Waiting for deliveries...</p>
            ) : (
                <div className="ball-list">
                    {balls.slice(0, 20).map((ball) => (
                        <div className="ball-row" key={ball.seq}>
                            <span className="ball-over">
                                {ball.overNumber}.{ball.ballNumber}
                            </span>

                            <span className={`ball-result ${ball.wicket ? 'wicket' : ball.runs === 4 || ball.runs === 6 ? 'boundary' : ''
                                }`}>
                                {ball.wicket ? 'W' : ball.runs}
                            </span>

                            <span className="ball-description">
                                {ball.wicket
                                    ? 'Wicket'
                                    : ball.extraType
                                        ? `${ball.extraType} · ${ball.runs} runs`
                                        : `${ball.batterRuns} runs`}
                            </span>

                            {ball.runs === 6 && <Zap size={15} className="accent" />}
                            {ball.wicket && <CircleDot size={15} className="danger-text" />}
                        </div>
                    ))}
                </div>
            )}
        </section>
    )
}