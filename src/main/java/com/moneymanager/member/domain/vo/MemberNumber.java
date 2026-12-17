package com.moneymanager.member.domain.vo;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.security.SecureRandom;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.domain.vo<br>
 * 파일이름       : MemberNumber<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-10<br>
 * 역할              : 회원 외부용 식별자
 * </p>
 */
@Getter
@EqualsAndHashCode
public class MemberNumber {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private final String value;

	private MemberNumber(String value) {
		this.value = value;
	}

	public static MemberNumber of(String value) {
		if(value == null || !value.matches("M\\d{11}")) {
			throw new IllegalArgumentException("잘못된 회원번호입니다. number=" + value);
		}

		return new MemberNumber(value);
	}

	public static MemberNumber generate() {
		String number = String.format("%011d", SECURE_RANDOM.nextLong(100_000_000_000L));

		return new MemberNumber("M" + number);
	}

}