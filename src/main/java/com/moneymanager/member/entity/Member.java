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

}