package com.moneymanager.member.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.enums<br>
 * 파일이름       : Gender<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-11<br>
 * 역할              : 회원 성별
 * </p>
 */
@Getter
public enum Gender {

	NORMAL("N"),
	MALE("M"),
	FEMALE("F");

	private final String value;

	Gender(String value) {
		this.value = value;
	}

	public static Gender from(String gender) {
		return Arrays.stream(Gender.values())
				.filter(g -> g.value.equals(gender))
				.findFirst()
				.orElseThrow(
						() -> new IllegalArgumentException("잘못된 회원 성별입니다: " + gender)
				);
	}
}