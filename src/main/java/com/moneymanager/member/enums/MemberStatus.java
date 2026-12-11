package com.moneymanager.member.enums;

import lombok.Getter;

import java.util.Arrays;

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

	public static MemberStatus from(String status) {
		return Arrays.stream(MemberStatus.values())
				.filter(values -> values.status.equals(status))
				.findFirst()
				.orElseThrow(
						() -> new IllegalArgumentException("잘못된 상태입니다: " + status)
				);
	}

}