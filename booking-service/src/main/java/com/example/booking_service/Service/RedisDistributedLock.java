package com.example.booking_service.Service;

import com.example.booking_service.Exception.SeatLockedException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RedisDistributedLock {

    private final StringRedisTemplate redisTemplate;

    public RedisDistributedLock(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String lock(String eventId, String seatId) throws SeatLockedException {
        String uniqueKey = UUID.randomUUID().toString();
        Boolean success = redisTemplate.opsForValue().setIfAbsent(
                "eventId:"+eventId+":"+"seatId:"+seatId,
                uniqueKey,
                Duration.ofSeconds(600)
        );
        if(Boolean.FALSE.equals(success)){
            throw new SeatLockedException("Seat Already Being Booked");
        }
        return uniqueKey;
    }

    public void release(String eventId, String seatId) {
        redisTemplate.delete("eventId:"+eventId+":"+"seatId:"+seatId);
    }
}
