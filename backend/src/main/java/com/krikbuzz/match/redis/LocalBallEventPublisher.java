package com.krikbuzz.match.redis;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.krikbuzz.match.dto.BallEvent;
import com.krikbuzz.match.websocket.BallBroadcaster;

@Component
@ConditionalOnProperty(name = "app.redis.enabled", havingValue = "false", matchIfMissing = true)
public class LocalBallEventPublisher implements BallEventPublisher {

    private final BallBroadcaster broadcaster;

    public LocalBallEventPublisher(BallBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @Override
    public void publish(BallEvent event) {
        broadcaster.publish(event);
    }
}
