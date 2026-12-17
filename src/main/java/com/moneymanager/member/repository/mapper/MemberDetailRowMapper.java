package com.moneymanager.member.repository.mapper;

import com.moneymanager.member.entity.MemberDetail;
import com.moneymanager.member.enums.Gender;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.repository.mapper<br>
 * 파일이름       : MemberDetailRowMapper<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-12<br>
 * 역할              : 회원 상세 정보 매핑
 * </p>
 */
public class MemberDetailRowMapper implements RowMapper<MemberDetail> {

	@Override
	public MemberDetail mapRow(ResultSet rs, int rowNum) throws SQLException {
		Timestamp loginAt = rs.getTimestamp("login_at");

		return MemberDetail.restore(
				rs.getString("member_id"),
				Gender.from(rs.getString("gender")),
				rs.getString("profile"),
				rs.getInt("point"),
				rs.getInt("consecutive_days"),
				rs.getInt("image_limit"),
				loginAt != null ? loginAt.toLocalDateTime() : null,
				rs.getInt("login_fail_count")
		);
	}

}