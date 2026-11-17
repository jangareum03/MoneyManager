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

	public String getValue(String key) {
		return redisTemplate.opsForValue().get(key);
	}

}