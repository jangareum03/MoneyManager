package com.moneymanager.member.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.repository<br>
 * 파일이름       : RedisRepository<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : Redis 데이터를 조작
 * </p>
 */
@Repository
@RequiredArgsConstructor
public class RedisRepository {

	private final StringRedisTemplate redisTemplate;

	public void save(String key, String value, Duration timeout) {
		redisTemplate.opsForValue().set(key, value, timeout);
	}

	public Long increment(String key) {
		return redisTemplate.opsForValue().increment(key);
	}

	public void decrement(String key) {
		redisTemplate.opsForValue().decrement(key);
	}

	public String getValue(String key) {
		return getValue(key, String.class);
	}

	public <T> T getValue(String key, Class<T> type) {
		String value =  redisTemplate.opsForValue().get(key);

		if(value == null) {
			return null;
		}

		if(type == String.class) {
			return type.cast(value);
		}

		if(type == Integer.class) {
			return type.cast(Integer.parseInt(value));
		}

		if(type == Long.class) {
			return type.cast(Long.parseLong(value));
		}

		throw new IllegalArgumentException("지원하지 않은 타입입니다: " + type);
	}

	public void deleteKey(String key) {
		if(exists(key)) {
			redisTemplate.delete(key);
		}
	}

	public boolean exists(String key) {
		return redisTemplate.hasKey(key);
	}

	public void setExpire(String key, Duration timeout) {
		redisTemplate.expire(key, timeout);
	}

}