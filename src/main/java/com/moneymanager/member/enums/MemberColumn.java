package com.moneymanager.member.enums;

import lombok.Getter;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.enums<br>
 * 파일이름       : MemberColumn<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-11<br>
 * 역할              : 회원 테이블 컬럼 정의
 * </p>
 */
@Getter
public enum MemberColumn {

	USERNAME("username"),
	EMAIL("email");

	private final String columnName;

	MemberColumn(String columnName) {
		this.columnName = columnName;
	}

}