package com.moneymanager.global.validation;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.validation<br>
 * 파일이름       : EmailValidator<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : 이메일 형식 검증
 * </p>
 */
public final class EmailValidator {

	private EmailValidator() {}

	public static boolean isValid(String email) {
		if(email == null || email.isBlank()) {
			return false;
		}

		int atIndex = email.indexOf('@');

		return atIndex > 0
				&& atIndex == email.lastIndexOf('@')
				&& atIndex < email.length() - 1;
	}

}