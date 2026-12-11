package com.moneymanager.member.repository.sql;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.repository.sql<br>
 * 파일이름       : MemberDetailSql<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-12<br>
 * 역할              : 회원 상세정보 테이블(tb_member_detail) SQL
 * </p>
 */
public final class MemberDetailSql {

	private MemberDetailSql() {}

	public static final String INSERT = """
			INSERT INTO tb_member_detail (
				member_id,
				gender
			)
			VALUES (
				:id,
				:gender
			)
			""";

}