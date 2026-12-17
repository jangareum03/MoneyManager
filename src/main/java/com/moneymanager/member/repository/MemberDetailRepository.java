package com.moneymanager.member.repository;

import com.moneymanager.member.entity.MemberDetail;
import com.moneymanager.member.repository.sql.MemberDetailSql;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.repository<br>
 * 파일이름       : MemberDetailRepository<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-12<br>
 * 역할              : 회원 상세정보 테이블(tb_member_detail) 데이터를 조작
 * </p>
 */
@Repository
public class MemberDetailRepository {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	public MemberDetailRepository(DataSource dataSource) {
		this.jdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
	}

	public void insert(MemberDetail memberDetail) {
		MapSqlParameterSource params = new MapSqlParameterSource();
		params.addValue("id", memberDetail.getMemberId());
		params.addValue("gender", memberDetail.getGender().getValue());

		jdbcTemplate.update(MemberDetailSql.INSERT, params);
	}

}