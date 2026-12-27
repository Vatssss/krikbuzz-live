import { Sparkles } from 'lucide-react'

export default function Commentary({ commentaries }) {
    return (
        <section className="panel">
            <div className="section-heading">
                <div>
                    <span className="eyebrow">POWERED BY AI</span>
                    <h2>AI commentary</h2>
                </div>
                <Sparkles size={19} className="accent" />
            </div>

            {commentaries.length === 0 ? (
                <p className="empty">AI commentary will appear here...</p>
            ) : (
                <div className="commentary-list">
                    {commentaries.slice(0, 10).map((item) => (
                        <article className="commentary-item" key={item.id}>
                            <span className="commentary-over">BALL #{item.ballSeq}</span>
                            <p>{item.text}</p>
                        </article>
                    ))}
                </div>
            )}
        </section>
    )
}