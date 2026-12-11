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

	private MemberDetail(String memberId, Gender gender, String profile, Integer point, Integer consecutiveDays, Integer imageLimit, LocalDateTime loginAt, Integer loginFailCount) {
		this.memberId = memberId;
		this.gender = gender;
		this.profile = profile;
		this.point = point;
		this.consecutiveDays = consecutiveDays;
		this.imageLimit = imageLimit;
		this.loginAt = loginAt;
		this.loginFailCount = loginFailCount;
	}

	public static MemberDetail create(String memberId, Gender gender) {
		return new MemberDetail(memberId, gender, null, 0, 0, 0, null, 0);
	}

	public static MemberDetail restore(String memberId, Gender gender, String profile, Integer point, Integer consecutiveDays, Integer imageLimit, LocalDateTime loginAt, Integer loginFailCount) {
		return new MemberDetail(memberId, gender, profile, point, consecutiveDays, imageLimit, loginAt, loginFailCount);
	}

}