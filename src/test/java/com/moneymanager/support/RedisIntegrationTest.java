package com.moneymanager.support;

import com.moneymanager.member.repository.RedisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * <p>
 * 패키지이름   : com.moneymanager.support<br>
 * 파일이름       : RedisIntegrationTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : Redis 통합 테스트 클래스
 * </p>
 */
@SpringBootTest
@ActiveProfiles("dev")
public abstract class  RedisIntegrationTest {

	@Autowired
	protected RedisRepository redisRepository;

	@Autowired
	protected RedisTemplate<String, String> redisTemplate;

}