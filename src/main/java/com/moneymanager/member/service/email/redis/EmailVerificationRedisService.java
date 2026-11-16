package com.moneymanager.member.service.email.redis;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.member.repository.RedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.redis<br>
 * 파일이름       : EmailVerificationRedisService<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : 이메일 인증 관련 데이터를 Redis에서 관리
 * </p>
 */
@Service
@RequiredArgsConstructor
public class EmailVerificationRedisService {

	private final RedisRepository redisRepository;

	@WorkStep("Redis 인증코드 조회")
	public String getVerificationCode(String email) {
		return redisRepository.getValue(getCodeKey(email));
	}

	private String getCodeKey(String email) {
		return "email:verification:" + email;
	}

}