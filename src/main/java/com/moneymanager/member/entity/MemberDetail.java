package com.moneymanager.member.entity;

import com.moneymanager.member.enums.Gender;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.entity<br>
 * 파일이름       : MemberDetail<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-11<br>
 * 역할              : tb_member_detail 테이블
 * </p>
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberDetail {

	private String memberId;
	private Gender gender;
	private String profile;
	private Integer point;
	private Integer consecutiveDays;
	private Integer imageLimit;
	private LocalDateTime loginAt;
	private Integer loginFailCount;

}