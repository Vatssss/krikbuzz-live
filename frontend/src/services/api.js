
const API_BASE = "/api";
const TOKEN_KEY = "krikbuzz_token";

// --------------------
// Authentication helpers
// --------------------

export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
    localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
    localStorage.removeItem(TOKEN_KEY);
}

// --------------------
// Generic API helpers
// --------------------

export async function apiGet(path) {
    const response = await fetch(`${API_BASE}${path}`, {
        headers: {
            ...(getToken()
                ? { Authorization: `Bearer ${getToken()}` }
                : {})
        }
    });

    if (!response.ok) {
        throw new Error(`API request failed: ${response.status}`);
    }

    return response.json();
}

export async function apiPost(path, body) {
    const response = await fetch(`${API_BASE}${path}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            ...(getToken()
                ? { Authorization: `Bearer ${getToken()}` }
                : {})
        },
        body: JSON.stringify(body)
    });

    const data = await response.json().catch(() => null);

    if (!response.ok) {
        throw new Error(
            data?.message || data?.error || `API request failed: ${response.status}`
        );
    }

    return data;
}

// --------------------
// Authentication APIs
// --------------------
const USER_KEY = "krikbuzz_user";

export function getStoredUser() {
    try {
        return JSON.parse(localStorage.getItem(USER_KEY));
    } catch {
        return null;
    }
}

export function setStoredUser(user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearAuth() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
}

export async function signup(userData) {
    const data = await apiPost("/auth/signup", userData);
    setToken(data.token);
    setStoredUser(data.user);
    return data;
}

export async function login(credentials) {
    const data = await apiPost("/auth/login", credentials);
    setToken(data.token);
    setStoredUser(data.user);
    return data;
}

export function logout() {
    clearAuth();
}

// --------------------
// Match APIs
// --------------------

export function getScoreboard(matchId) {
    return apiGet(`/matches/${matchId}/scoreboard`);
}

export function getBalls(matchId, since = 0) {
    return apiGet(`/matches/${matchId}/balls?since=${since}`);
}

export function getCommentary(matchId) {
    return apiGet(`/matches/${matchId}/commentary`);
}

// --------------------
// Prediction APIs
// --------------------

export function submitPrediction(matchId, prediction) {
    return apiPost(`/matches/${matchId}/predictions`, prediction);
}

export function getLeaderboard(matchId) {
    return apiGet(`/matches/${matchId}/leaderboard`);
}

// --------------------
// WebSocket live connection
// --------------------

export function connectToMatch(matchId, since, onBall, onStatus) {
    let lastSeq = Number(since) || 0;
    let socket = null;
    let reconnectTimer = null;
    let reconnectDelay = 1000;
    let active = true;

    const maxReconnectDelay = 10000;

    function connect() {
        if (!active) return;

        const protocol =
            window.location.protocol === "https:" ? "wss:" : "ws:";

        const url =
            `${protocol}//${window.location.host}/ws` +
            `?matchId=${encodeURIComponent(matchId)}` +
            `&since=${lastSeq}`;

        socket = new WebSocket(url);

        socket.onopen = () => {
            reconnectDelay = 1000;
            onStatus?.("connected");
        };

        socket.onmessage = (message) => {
            try {
                const event = JSON.parse(message.data);

                if (event.type !== "ball") return;

                const seq = Number(event.seq);

                if (!Number.isFinite(seq) || seq <= lastSeq) return;

                lastSeq = seq;
                onBall?.(event);
            } catch (error) {
                console.error("Invalid WebSocket message:", error);
            }
        };

        socket.onerror = () => {
            onStatus?.("error");
        };

        socket.onclose = () => {
            if (!active) return;

            onStatus?.("reconnecting");

            reconnectTimer = setTimeout(connect, reconnectDelay);

            reconnectDelay = Math.min(
                reconnectDelay * 2,
                maxReconnectDelay
            );
        };
    }

    connect();

    return {
        close() {
            active = false;

            if (reconnectTimer) {
                clearTimeout(reconnectTimer);
            }

            if (socket) {
                socket.close();
            }
        }
    };
}
