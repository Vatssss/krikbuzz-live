package com.krikbuzz.match.redis;

import com.krikbuzz.match.dto.BallEvent;

public interface BallEventPublisher {
    void publish(BallEvent event);

    default boolean shouldRunScheduledSimulator() {
        return true;
    }
}
