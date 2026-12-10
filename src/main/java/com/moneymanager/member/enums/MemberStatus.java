package com.moneymanager.member.enums;

import lombok.Getter;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.enums<br>
 * 파일이름       : MemberStatus<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-10<br>
 * 역할              : 회원상태
 * </p>
 */
@Getter
public enum MemberStatus {

	ACTIVE("A"),
	LOOKED("L"),
	RESTORE("R"),
	DELETED("D");

	private final String status;

	MemberStatus(String status) {
		this.status = status;
	}

}