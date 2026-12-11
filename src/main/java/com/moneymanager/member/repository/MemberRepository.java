package com.moneymanager.member.repository;

import com.moneymanager.member.entity.Member;
import com.moneymanager.member.enums.MemberColumn;
import com.moneymanager.member.repository.sql.MemberSql;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.repository<br>
 * 파일이름       : MemberRepository<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-08-11<br>
 * 역할             : 회원 테이블(tb_member) 데이터를 조작
 * </p>
 */
@Repository
public class MemberRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MemberRepository(DataSource dataSource) {
        this.jdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
    }

    public void insert(Member member) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("id", member.getId());
        params.addValue("memberNum", member.getMemberNum().getValue());
        params.addValue("userName", member.getUserName());
        params.addValue("password", member.getPassword());
        params.addValue("name", member.getName());
        params.addValue("email", member.getEmail());
        params.addValue("birthDate", member.getBirthDate());

        jdbcTemplate.update(MemberSql.INSERT, params);
    }

    public boolean existsByUsername(String username) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("value", username);

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(MemberSql.existsBy(MemberColumn.USERNAME), params, Boolean.class));
    }
    public boolean existsByEmail(String email) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("value", email);

        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(MemberSql.existsBy(MemberColumn.EMAIL), params, Boolean.class));
    }

}