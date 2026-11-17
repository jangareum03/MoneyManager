package com.moneymanager.member.service.email.redis;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.properties.VerificationCodeProperties;
import com.moneymanager.global.util.HmacGenerator;
import com.moneymanager.member.repository.RedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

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

	private final HmacGenerator hmacGenerator;
	private final RedisRepository redisRepository;
	private final VerificationCodeProperties codeProperties;

	@WorkStep("Redis 인증코드 저장")
	public void saveVerificationCode(String email, String code) {
		String key = getCodeKey(email);
		String hashCode = hmacGenerator.generate(code);
		Duration ttl = codeProperties.getTtl();

		redisRepository.save(key, hashCode, ttl);
	}

	@WorkStep("Redis 인증코드 조회")
	public String getVerificationCode(String email) {
		return redisRepository.getValue(getCodeKey(email));
	}

	private String getCodeKey(String email) {
		return "email:verification:" + email;
	}

}