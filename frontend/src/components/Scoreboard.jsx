export default function Scoreboard({ scoreboard }) {
    if (!scoreboard) {
        return <section className="panel loading">Loading scoreboard...</section>
    }

    const innings = scoreboard.innings || []

    return (
        <section className="score-panel">
            <div className="match-heading">
                <div>
                    <span className="eyebrow">INTERNATIONAL CRICKET</span>
                    <h1>{scoreboard.teamA} <span className="muted">vs</span> {scoreboard.teamB}</h1>
                </div>
                <span className={`status ${scoreboard.status === 'LIVE' ? 'live' : ''}`}>
                    {scoreboard.status}
                </span>
            </div>

            <div className="innings-grid">
                {innings.map((item) => (
                    <div className="innings-card" key={item.innings}>
                        <span className="eyebrow">
                            {item.innings === 1 ? '1ST INNINGS' : '2ND INNINGS'}
                        </span>
                        <h2>{item.battingTeam}</h2>
                        <div className="score">
                            {item.runs}/{item.wickets}
                        </div>
                        <div className="score-details">
                            <span>Overs <strong>{item.overs}</strong></span>
                            <span>Run rate <strong>{Number(item.runRate).toFixed(2)}</strong></span>
                        </div>
                    </div>
                ))}
            </div>
        </section>
    )
}