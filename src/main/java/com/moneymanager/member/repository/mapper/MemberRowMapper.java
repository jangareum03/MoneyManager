package com.moneymanager.member.repository.mapper;

import com.moneymanager.member.domain.vo.MemberNumber;
import com.moneymanager.member.entity.Member;
import com.moneymanager.member.enums.MemberRole;
import com.moneymanager.member.enums.MemberStatus;
import com.moneymanager.member.enums.MemberType;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.mapper<br>
 * 파일이름       : MemberRowMapper<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-11<br>
 * 역할              : 회원 entity 매핑
 * </p>
 */
public class MemberRowMapper implements RowMapper<Member> {

	@Override
	public Member mapRow(ResultSet rs, int rowNum) throws SQLException {
		Timestamp createdAt = rs.getTimestamp("created_at");
		Timestamp deletedAt = rs.getTimestamp("deleted_at");

		return Member.restore(
				rs.getString("id"),
				MemberNumber.of(rs.getString("member_num")),
				MemberType.from(rs.getString("type")),
				MemberStatus.from(rs.getString("status")),
				MemberRole.from(rs.getString("role")),
				rs.getString("username"),
				rs.getString("password"),
				rs.getString("name"),
				rs.getString("birthdate"),
				rs.getString("email"),
				createdAt != null ? createdAt.toLocalDateTime() : null,
				deletedAt != null ? deletedAt.toLocalDateTime() : null
		);
	}

}
