package com.moneymanager.member.enums;

import lombok.Getter;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.enums<br>
 * 파일이름       : MemberRole<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-10<br>
 * 역할              : 회원 권한
 * </p>
 */
@Getter
public enum MemberRole {

	USER("ROLE_USER");

	private final String role;

	MemberRole(String role) {
		this.role = role;
	}

}