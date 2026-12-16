package com.moneymanager.member.service.email.redis;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.global.properties.RedisVerificationProperties;
import com.moneymanager.global.util.HmacGenerator;
import com.moneymanager.global.util.SecureTokenGenerator;
import com.moneymanager.member.repository.RedisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

import static com.moneymanager.global.enums.ErrorCode.INTERNAL_SERVER_ERROR;
import static com.moneymanager.global.util.PersonalInfoMasker.maskEmail;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.redis<br>
 * 파일이름       : EmailVerificationRedisService<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : 이메일 인증 관련 데이터를 Redis에서 관리
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationRedisService {

	private final HmacGenerator hmacGenerator;
	private final RedisRepository redisRepository;
	private final RedisVerificationProperties redisVerificationProperties;

	@WorkStep("인증코드 저장")
	public void saveVerificationCode(String email, String code) {
		String key = getCodeKey(email);
		String hashCode = hmacGenerator.generate(code);
		Duration ttl = redisVerificationProperties.getExpiration().getCode();

		redisRepository.save(key, hashCode, ttl);
	}

	@WorkStep("인증완료 토큰 저장")
	public void saveVerificationToken(String  email) {
		String key = getTokenKey(email);
		String token = SecureTokenGenerator.generate();
		Duration ttl = redisVerificationProperties.getExpiration().getToken();

		redisRepository.save(key, token, ttl);
	}

	@WorkStep("이메일 발송 횟수 증가")
	public void incrementSendCount(String email) {
		String key = getSendKey(email);
		Duration ttl = redisVerificationProperties.getExpiration().getSend();

		Integer max =  redisVerificationProperties.getLimit().getMax();

		if(isBlocked(email)) {
			log.warn("이메일 발송 차단 - email={}, reason={}", maskEmail(email),  "발송 횟수 초과");

			throw new ApplicationException(ErrorCode.LIMIT_EXCEEDED, "error.member.email.exceed");
		}

		//발송 횟수 증가
		Long count = redisRepository.increment(key);
		if(count == null) {
			log.error("이메일 발송 횟수 증가 실패 - email={}", maskEmail(email));

			throw new ApplicationException(INTERNAL_SERVER_ERROR, "error.member.email.send");
		}

		//최초 증가 시 만료시간 설정
		if(count == 1L) {
			redisRepository.setExpire(key, ttl);
		}

		//최대 인증시도 초과한 경우
		if(count.equals(max.longValue())) {
			log.warn("이메일 발송 제한 도달 - email={}, count={}, max={}", maskEmail(email), count, max);

			blockEmailSending(email);
		}
	}

	@WorkStep("이메일 발송 차단")
	public void blockEmailSending(String email) {
		String key = getBlockKey(email);
		Duration ttl = redisVerificationProperties.getExpiration().getBlock();

		redisRepository.save(key, "BLOCKED", ttl);
	}

	@WorkStep("이메일 발송 횟수 차감")
	public void decrementSendCount(String email) {
		String key = getSendKey(email);

		if(redisRepository.exists(key)) {
			//발송 횟수 차감
			redisRepository.decrement(key);
		}
	}

	@WorkStep("인증코드 조회")
	public String getVerificationCode(String email) {
		return redisRepository.getValue(getCodeKey(email));
	}

	@WorkStep("인증토큰 조회")
	public boolean existsVerificationToken(String email) {
		return redisRepository.exists(getTokenKey(email));
	}

	@WorkStep("인증코드 삭제")
	public void deleteCodeKey(String email) {
		boolean deleted = redisRepository.delete(getCodeKey(email));

		if(!deleted) {
			log.debug("Redis 키 삭제 대상 없음 - key={}", maskEmail(email));
		}
	}

	@WorkStep("인증토큰 삭제")
	public void deleteVerificationToken(String email) {
		boolean deleted = redisRepository.delete(getTokenKey(email));

		if(!deleted) {
			log.debug("Redis 인증토큰 없어 삭제 불가 - key={}", maskEmail(email));
		}
	}

	private String getCodeKey(String email) {
		return "email:verification:code:" + email;
	}

	private String getSendKey(String email) {
		return "email:verification:send:" + email;
	}

	private String getBlockKey(String email) {
		return "email:verification:block:" + email;
	}

	private String getTokenKey(String email) {
		return "email:verification:token:" + email;
	}

	private boolean isBlocked(String email) {
		String key = getBlockKey(email);
		String value = redisRepository.getValue(key);

		return value != null && value.equals("BLOCKED");
	}

}