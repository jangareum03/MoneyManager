package com.moneymanager.member.service.application;

import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import com.moneymanager.member.entity.Member;
import com.moneymanager.member.entity.MemberDetail;
import com.moneymanager.member.enums.Gender;
import com.moneymanager.member.repository.MemberDetailRepository;
import com.moneymanager.member.repository.mapper.MemberDetailRowMapper;
import com.moneymanager.member.repository.mapper.MemberRowMapper;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.support.data.MemberData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberInfoServiceIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-16<br>
 * 역할              : MemberInfoService 통합 테스트
 * </p>
 */
@SpringBootTest
@ActiveProfiles("dev")
@DisplayName("MemberInfoService 통합 테스트")
class MemberInfoServiceIT {

	@Autowired
	private MemberInfoService target;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	private EmailVerificationRedisService verificationRedisService;

	@SpyBean
	private MemberDetailRepository memberDetailRepository;

	@Nested
	@DisplayName("회원가입 메서드는")
	class Register {

		@BeforeEach
		void setUp() {
			//기존 인증토큰 삭제
			verificationRedisService.deleteVerificationToken(MemberData.EMAIL);

			//인증토큰 저장
			verificationRedisService.saveVerificationToken(MemberData.EMAIL);
		}

		@Test
		@Transactional
		@DisplayName("정상적인 요청이면 회원정보를 저장한다.")
		void savesSuccess_whenRequestIsValid() {
			//given
			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.USERNAME,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19950101",
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);

			//when
			assertThatCode(() -> target.register(request))
					.doesNotThrowAnyException();

			//then
			Member savedMember = jdbcTemplate.queryForObject(
					"SELECT * FROM tb_member WHERE username = :username",
					new MapSqlParameterSource("username", request.username()),
					new MemberRowMapper()
			);

			assertThat(savedMember).isNotNull();

			assertThat(savedMember.getPassword()).isNotEqualTo(request.password());
			assertThat(passwordEncoder.matches(request.password(), savedMember.getPassword())).isTrue();

			MemberDetail savedDetail = jdbcTemplate.queryForObject(
					"SELECT * FROM tb_member_detail WHERE member_id = :id",
					new MapSqlParameterSource("id", savedMember.getId()),
					new MemberDetailRowMapper()
			);

			assertThat(savedDetail).isNotNull();
			assertThat(savedDetail.getGender()).isEqualTo(Gender.from(request.gender()));

			//인증토큰 삭제 확인
			assertThat(verificationRedisService.existsVerificationToken(savedMember.getEmail())).isFalse();
		}

		@Sql(scripts = {
				"/sql/clear-test.sql",
				"/sql/member-test-data.sql"
		})
		@Test
		@DisplayName("회원 정보 저장에 실패하면 롤백한다.")
		void rollback_whenMemberSavedFails() {
			//given
			MemberCreateRequest request = new MemberCreateRequest(
					"testuser01",
					MemberData.PASSWORD,
					MemberData.NAME,
					"19950101",
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);

			//when
			assertThatCode(() -> target.register(request))
					.isInstanceOf(ApplicationException.class);

			//then
			Integer countMember = jdbcTemplate.queryForObject(
					"SELECT COUNT(*) FROM tb_member WHERE username = :username",
					new MapSqlParameterSource("username" , request.username()),
					Integer.class
			);

			assertThat(countMember).isEqualTo(1);

			//인증토큰 존재 확인
			assertThat(verificationRedisService.existsVerificationToken(request.email())).isTrue();
		}

		@Sql(scripts = {
				"/sql/clear-test.sql"
		})
		@Test
		@DisplayName("회원 상세 정보 저장에 실패하면 롤백한다.")
		void rollback_whenMemberDetailSavedFails() {
			//given
			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.USERNAME,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19950101",
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);

			willThrow(
					new DuplicateKeyException("FK 중복")
			)
					.given(memberDetailRepository)
							.insert(any(MemberDetail.class));

			//when
			assertThatCode(() -> target.register(request))
					.isInstanceOf(ApplicationException.class);

			//then
			assertThat(
					jdbcTemplate.queryForObject(
							"SELECT COUNT(*) FROM tb_member WHERE username = :username",
							new MapSqlParameterSource("username" , request.username()),
							Integer.class
					)
			).isZero();

			assertThat(
					jdbcTemplate.queryForObject(
							"SELECT COUNT(*) FROM tb_member_detail",
							new MapSqlParameterSource("username" , request.username()),
							Integer.class
					)
			).isZero();

			//인증토큰 존재 확인
			assertThat(verificationRedisService.existsVerificationToken(request.email())).isTrue();
		}

	}

}