package com.moneymanager.member.repository.sql;

import com.moneymanager.member.enums.MemberColumn;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.repository<br>
 * 파일이름       : MemberSql<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-11<br>
 * 역할              : 회원 테이블(tb_member) SQL
 * </p>
 */
public final class MemberSql {

	private MemberSql() {}

	public static final String INSERT = """
				INSERT INTO tb_member (
					id,
					member_num,
					username,
					password,
					name,
					birthdate,
					email
				)
				VALUES (
					:id,
					:memberNum,
					:userName,
					:password,
					:name,
					:birthDate,
					:email
				)
			""";

	private static final String EXISTS = """
			SELECT
				CASE
					WHEN EXISTS (
						SELECT 1
							FROM tb_member
							WHERE %s = :value
					)
					THEN 1
					ELSE 0
				END
			FROM dual
			""";

	public static String existsBy(MemberColumn column) {
		return EXISTS.formatted(column.getColumnName());
	}

}