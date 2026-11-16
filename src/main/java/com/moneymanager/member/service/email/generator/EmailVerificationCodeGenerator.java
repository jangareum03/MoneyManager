package com.moneymanager.member.service.email.generator;

import com.moneymanager.global.annotation.WorkStep;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.generator<br>
 * 파일이름       : EmailVerificationCodeGenerator<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : 이메일 인증코드를 생성
 * </p>
 */
@Component
public class EmailVerificationCodeGenerator {

	private static final int CODE_LENGTH = 6;
	private static final String NUMERIC =  "0123456789";

	private final SecureRandom random = new SecureRandom();

	@WorkStep("이메일 인증코드 생성")
	public String generate() {
		StringBuilder sb = new StringBuilder(CODE_LENGTH);

		for(int i=0; i<CODE_LENGTH; i++) {
			sb.append(NUMERIC.charAt(random.nextInt(NUMERIC.length())));
		}

		return sb.toString();
	}

}