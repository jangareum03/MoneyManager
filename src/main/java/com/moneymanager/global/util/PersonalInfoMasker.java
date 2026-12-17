package com.moneymanager.global.util;


import com.moneymanager.global.validation.EmailValidator;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.util<br>
 * 파일이름       : PersonalInfoMasker<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : 개인정보 마스킹
 * </p>
 */
public final class PersonalInfoMasker {

	private PersonalInfoMasker() {}

	public static String maskEmail(String email) {
		if(!EmailValidator.isValid(email)) {
			throw new IllegalArgumentException("올바른 이메일 형식을 입력해주세요. email="+email);
		}

		int atIndex = email.indexOf('@');

		if(atIndex <= 5) {
			return email.charAt(0) + "***" + email.substring(atIndex);
		}

		return email.substring(0, 3) + "***" + email.substring(atIndex);
	}

}