package com.moneymanager.member.service.email.validation;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.global.util.HmacGenerator;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static com.moneymanager.global.enums.ErrorCode.*;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.email.validation<br>
 * 파일이름       : EmailAuthValidator<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : 이메일 인증 관련  유효성 검증
 * </p>
 */
@Component
@RequiredArgsConstructor
public class EmailAuthValidator {

	private static final String CODE_REGEX = "\\d{6}$";

	private final EmailVerificationRedisService redisService;
	private final HmacGenerator hmacGenerator;

	public void validateEmailCode(String email, String code) {
		validateEmailCodeFormat(code);
		validateEmailCodeMatch(email, code);
	}

	@WorkStep("이메일 인증코드 형식 검증")
	private void validateEmailCodeFormat(String code) {
		if(code == null || code.trim().isBlank()) {
			throw new ApplicationException(REQUIRED_VALUE, "error.member.emailCode.required");
		}

		if(!code.matches(CODE_REGEX)) {
			throw new ApplicationException(INVALID_FORMAT, "error.member.emailCode.invalid");
		}
	}

	@WorkStep("이메일 인증코드 일치 검증")
	private void validateEmailCodeMatch(String email, String code) {
		String savedCode = redisService.getVerificationCode(email);

		if(savedCode == null) {
			throw new ApplicationException(DATA_EXPIRED, "error.member.email.expired");
		}

		String hashCode = hmacGenerator.generate(code);

		if(!savedCode.equals(hashCode)) {
			throw new ApplicationException(MISMATCH, "error.member.emailCode.mismatch");
		}
	}

}