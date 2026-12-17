package com.example.demo.utils.redis;

import java.time.Duration;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

// Redis er common kaj. Je kono feature (payment, user, loan...) eta use korte pare.
// Object ke JSON banaye Redis e rakhe, abar JSON theke object banaye ferot dey.
// Key gula RedisKeys theke nao.
@Service
public class RedisService {

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;

    public RedisService(StringRedisTemplate redis, JsonMapper jsonMapper) {
        this.redis = redis;
        this.jsonMapper = jsonMapper;
    }

    // Redis command: SET key "{json}" EX ttl   (ttl par hole Redis nije muche dey)
    public void save(String key, Object value, Duration ttl) {
        String json = jsonMapper.writeValueAsString(value);
        try {
            redis.opsForValue().set(key, json, ttl);
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
    }

    // Redis command: GET key   -> object. Key na thakle (ba TTL sesh) empty.
    public <T> Optional<T> get(String key, Class<T> type) {
        String json;
        try {
            json = redis.opsForValue().get(key);
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
        if (json == null) {
            return Optional.empty();
        }
        return Optional.of(jsonMapper.readValue(json, type));
    }

    // Redis command: TTL key   -> muche jete r koto second baki
    public long secondsLeft(String key) {
        try {
            Long seconds = redis.getExpire(key);
            return seconds == null ? 0 : seconds;
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
    }

    // Redis bondho thakle API 500 er bodole 503 "Redis is not available" dey
    private static ResponseStatusException unavailable(DataAccessException e) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Redis is not available", e);
    }
}
