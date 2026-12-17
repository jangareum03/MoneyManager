package com.moneymanager.member.entity;

import com.moneymanager.member.domain.vo.MemberNumber;
import com.moneymanager.member.enums.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.entity<br>
 * 파일이름       : Member<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-10<br>
 * 역할              : tb_member 테이블
 * </p>
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

	private String id;
	private MemberNumber memberNum;
	private MemberType type;
	private MemberStatus status;
	private MemberRole role;
	private String userName;
	private String password;
	private String name;
	private String birthDate;
	private String email;
	private LocalDateTime createdAt;
	private LocalDateTime deletedAt;

	private Member(String id, MemberNumber number, MemberType type, MemberStatus status, MemberRole role, String userName, String password, String name, String birthDate, String email,  LocalDateTime createdAt, LocalDateTime deletedAt) {
		this.id = id;
		this.memberNum = number;
		this.type = type;
		this.status = status;
		this.role = role;
		this.userName = userName;
		this.password = password;
		this.name = name;
		this.birthDate = birthDate;
		this.email = email;
		this.createdAt = createdAt;
		this.deletedAt = deletedAt;
	}

	public static Member create(String id, MemberNumber number, String userName, String password, String name, String birthDate, String email) {
		return new Member(id, number, MemberType.COMMON, MemberStatus.ACTIVE, MemberRole.USER, userName, password, name, birthDate, email, null, null);
	}

	public static Member restore(String id, MemberNumber number, MemberType type, MemberStatus status, MemberRole role, String userName, String password, String name, String birthDate, String email, LocalDateTime createdAt, LocalDateTime deletedAt) {
		return new Member(id, number, type, status, role, userName, password, name, birthDate, email, createdAt, deletedAt);
	}

}