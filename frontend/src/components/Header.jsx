
import { LogIn, LogOut, Radio, UserRound } from 'lucide-react'

export default function Header({
    connection,
    user,
    onLogin,
    onLogout,
}) {
    return (
        <header className="header">
            <div className="brand">
                <div className="brand-icon">K</div>
                <span>KRIK<span className="accent">BUZZ</span></span>
                <span className="brand-live">LIVE</span>
            </div>

            <div className="header-actions">
                <div className="connection">
                    <Radio size={16} />
                    <span className={`connection-dot ${connection}`} />
                    {connection === 'connected' ? 'Live connection' : connection}
                </div>

                {user ? (
                    <div className="user-menu">
                        <div className="user-avatar">
                            <UserRound size={17} />
                        </div>

                        <span className="user-name">
                            {user.name || user.email}
                        </span>

                        <button className="header-auth-button" onClick={onLogout}>
                            <LogOut size={15} />
                            Logout
                        </button>
                    </div>
                ) : (
                    <button className="header-auth-button" onClick={onLogin}>
                        <LogIn size={16} />
                        Sign in
                    </button>
                )}
            </div>
        </header>
    )
}
