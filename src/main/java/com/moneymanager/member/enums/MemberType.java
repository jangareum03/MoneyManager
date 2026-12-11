package com.moneymanager.member.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.enums<br>
 * 파일이름       : MemberType<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-10<br>
 * 역할              :  회원유형
 * </p>
 */
@Getter
public enum MemberType {

	COMMON("C"),
	KAKAO("K"),
	GOOGLE("G"),
	NAVER("N");

	private final String type;

	MemberType(String type) {
		this.type = type;
	}

	public static MemberType from(String type) {
		return Arrays.stream(MemberType.values())
				.filter(memberType -> memberType.type.equals(type))
				.findFirst()
				.orElseThrow(
						() -> new IllegalArgumentException("잘못된 회원 유형입니다: " + type)
				);
	}
}