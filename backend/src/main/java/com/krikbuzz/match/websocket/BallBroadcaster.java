package com.krikbuzz.match.websocket;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.krikbuzz.match.dto.BallEvent;

import tools.jackson.databind.ObjectMapper;

@Component
public class BallBroadcaster {

	private final ObjectMapper objectMapper;

	private final Map<String, Map<String, ClientState>> subscribers = new ConcurrentHashMap<>();

	public BallBroadcaster(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	public void subscribe(String matchId, WebSocketSession session, long since) {
		ClientState state = new ClientState(session, since);
		subscribers.computeIfAbsent(matchId, key -> new ConcurrentHashMap<>()).put(session.getId(), state);
	}

	public void unsubscribe(String matchId, String sessionId) {
		Map<String, ClientState> clients = subscribers.get(matchId);

		if (clients != null) {
			clients.remove(sessionId);

			if (clients.isEmpty()) {
				subscribers.remove(matchId, clients);
			}
		}
	}

	// Send persisted balls in sequence order during initial replay.
	public void replay(String matchId, String sessionId, BallEvent event) {
		ClientState state = findClient(matchId, sessionId);
		if (state != null) {
			state.sendReplay(event);
		}
	}

	// Finish replay, then flush events received while replay was running.
	public void finishReplay(String matchId, String sessionId) {
		ClientState state = findClient(matchId, sessionId);
		if (state != null) {
			state.finishReplay();
		}
	}

	// Called after a ball has been saved to the database.
	public void publish(BallEvent event) {
		Map<String, ClientState> clients = subscribers.get(event.matchId());

		if (clients == null) {
			return;
		}

		for (ClientState client : clients.values()) {
			client.sendLive(event);
		}
	}

	private ClientState findClient(String matchId, String sessionId) {
		Map<String, ClientState> clients = subscribers.get(matchId);
		return clients == null ? null : clients.get(sessionId);
	}

	private class ClientState {
		private final WebSocketSession session;
		private final TreeMap<Long, BallEvent> pending = new TreeMap<>();

		private long lastSentSeq;
		private boolean replaying = true;

		ClientState(WebSocketSession session, long since) {
			this.session = session;
			this.lastSentSeq = since;
		}

		synchronized void sendReplay(BallEvent event) {
			if (event.seq() <= lastSentSeq) {
				return;
			}

			send(event);
		}

		synchronized void sendLive(BallEvent event) {
			if (event.seq() <= lastSentSeq) {
				return;
			}

			if (replaying) {
				pending.put(event.seq(), event);
				return;
			}

			send(event);
		}

		synchronized void finishReplay() {
			replaying = false;

			for (BallEvent event : pending.values()) {
				if (event.seq() > lastSentSeq) {
					send(event);
				}
			}

			pending.clear();
		}

		private void send(BallEvent event) {
			try {
				if (session.isOpen()) {
					String json = objectMapper.writeValueAsString(event);
					session.sendMessage(new TextMessage(json));
					lastSentSeq = event.seq();
				}
			} catch (IOException exception) {
				try {
					session.close();
				} catch (IOException ignored) {
					// Session is already unavailable.
				}
			}
		}
	}
}