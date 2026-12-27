package com.krikbuzz.match.websocket;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import com.krikbuzz.match.dto.BallEvent;
import com.krikbuzz.match.entity.Ball;
import com.krikbuzz.match.service.MatchService;

@Component
public class MatchWebSocketHandler extends TextWebSocketHandler {

	private final MatchService matchService;
	private final BallBroadcaster broadcaster;

	public MatchWebSocketHandler(MatchService matchService, BallBroadcaster broadcaster) {
		this.matchService = matchService;
		this.broadcaster = broadcaster;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		var params = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams();

		String matchId = params.getFirst("matchId");
		String sinceValue = params.getFirst("since");

		if (matchId == null || matchId.isBlank()) {
			session.close(CloseStatus.BAD_DATA);
			return;
		}

		long since = 0;

		try {
			if (sinceValue != null) {
				since = Long.parseLong(sinceValue);
			}

			if (since < 0) {
				throw new NumberFormatException("since cannot be negative");
			}
		} catch (NumberFormatException exception) {
			session.close(CloseStatus.BAD_DATA);
			return;
		}

		try {
			matchService.getMatch(matchId);

			// Subscribe before reading persisted balls to avoid a replay/live gap.
			broadcaster.subscribe(matchId, session, since);

			List<Ball> missedBalls = matchService.getBalls(matchId, since);

			for (Ball ball : missedBalls) {
				broadcaster.replay(matchId, session.getId(), BallEvent.from(ball));
			}

			broadcaster.finishReplay(matchId, session.getId());

		} catch (Exception exception) {
			session.close(CloseStatus.SERVER_ERROR);
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		var params = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams();

		String matchId = params.getFirst("matchId");

		if (matchId != null) {
			broadcaster.unsubscribe(matchId, session.getId());
		}
	}
}