package com.project.fincore.global.idempotency;

import lombok.RequiredArgsConstructor;
import com.project.fincore.global.exception.BusinessException;
import com.project.fincore.global.exception.ErrorCode;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class IdempotencyKeyManager {
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate stringRedisTemplate;

    public String acquire(String namespace, Long resourceId, String idempotencyKey) {
        if (!StringUtils.hasText(idempotencyKey)) {
            return null;
        }

        String redisKey = namespace + ":" + resourceId + ":" + idempotencyKey;
        Boolean acquired = stringRedisTemplate.opsForValue()
                .setIfAbsent(redisKey, "PROCESSING", DEFAULT_TTL);

        if (!Boolean.TRUE.equals(acquired)) {
            throw new BusinessException(ErrorCode.COMMON_DUPLICATE_REQUEST);
        }

        return redisKey;
    }

    public void release(String redisKey) {
        if (StringUtils.hasText(redisKey)) {
            stringRedisTemplate.delete(redisKey);
        }
    }

    public void complete(String redisKey) {
        if (StringUtils.hasText(redisKey)) {
            stringRedisTemplate.opsForValue().set(redisKey, "COMPLETED", DEFAULT_TTL);
        }
    }
}
