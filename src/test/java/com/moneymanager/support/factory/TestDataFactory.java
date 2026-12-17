package com.moneymanager.support.factory;

import com.moneymanager.member.domain.vo.MemberNumber;
import com.moneymanager.member.entity.Member;
import com.moneymanager.support.data.MemberData;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * <p>
 * 패키지이름   : com.moneymanager.support.factory<br>
 * 파일이름       : TestDataFactory<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-11<br>
 * 역할              : 테스트에 필요한 객체 생성
 * </p>
 */
public class TestDataFactory {

	private final PasswordEncoder passwordEncoder;

	public TestDataFactory(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	public Member createMember() {
		return Member.create(
				MemberData.ID,
				MemberNumber.of(MemberData.NUMBER),
				MemberData.USERNAME,
				passwordEncoder.encode(MemberData.PASSWORD),
				MemberData.NAME,
				null,
				MemberData.EMAIL
		);
	}

	public Member createMember(String birthdate) {
		return Member.create(
				MemberData.ID,
				MemberNumber.of(MemberData.NUMBER),
				MemberData.USERNAME,
				passwordEncoder.encode(MemberData.PASSWORD),
				MemberData.NAME,
				birthdate,
				MemberData.EMAIL
		);
	}

	public Member createMember(String username, String name, String birthdate, String email) {
		return Member.create(
				MemberData.ID,
				MemberNumber.of(MemberData.NUMBER),
				username,
				passwordEncoder.encode(MemberData.PASSWORD),
				name,
				birthdate,
				email
		);
	}

}