package com.moneymanager.global.util;

import com.moneymanager.global.annotation.WorkStep;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.util<br>
 * 파일이름       : SecureTokenGenerator<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-08<br>
 * 역할              : SecureRandom으로 해시값 생성
 * </p>
 */
public class SecureTokenGenerator {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final int TOKEN_BYTE_LENGTH = 32;

	private SecureTokenGenerator() {}

	@WorkStep("무작위 해시값 생성")
	public static String generate() {
		byte[] bytes = new byte[TOKEN_BYTE_LENGTH];

		SECURE_RANDOM.nextBytes(bytes);

		return Base64.getUrlEncoder()
				.withoutPadding()
				.encodeToString(bytes);
	}

}