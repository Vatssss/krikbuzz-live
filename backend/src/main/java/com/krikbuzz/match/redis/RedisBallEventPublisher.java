package com.krikbuzz.match.redis;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Component;

import com.krikbuzz.match.dto.BallEvent;
import com.krikbuzz.match.websocket.BallBroadcaster;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "app.redis.enabled", havingValue = "true")
public class RedisBallEventPublisher implements BallEventPublisher {

    public static final String CHANNEL = "krikbuzz:match:balls";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final BallBroadcaster broadcaster;
    private final String instanceId = UUID.randomUUID().toString();

    public RedisBallEventPublisher(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            BallBroadcaster broadcaster) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.broadcaster = broadcaster;
    }

    @Override
    public boolean shouldRunScheduledSimulator() {
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(
                "krikbuzz:simulator:leader", instanceId, Duration.ofMillis(2500));
        return Boolean.TRUE.equals(acquired);
    }

    @Override
    public void publish(BallEvent event) {
        try {
            redisTemplate.convertAndSend(CHANNEL, objectMapper.writeValueAsString(event));
        } catch (JacksonException exception) {
            throw new IllegalStateException("Could not serialize ball event for Redis", exception);
        }
    }

    public void receive(String payload) {
        try {
            BallEvent event = objectMapper.readValue(payload, BallEvent.class);
            broadcaster.publish(event);
        } catch (JacksonException exception) {
            throw new IllegalArgumentException("Invalid ball event received from Redis", exception);
        }
    }
}
