package com.moneymanager.member.repository;

import com.moneymanager.member.entity.Member;
import com.moneymanager.member.entity.MemberDetail;
import com.moneymanager.member.enums.Gender;
import com.moneymanager.member.repository.mapper.MemberDetailRowMapper;
import com.moneymanager.support.RepositoryIntegrationTest;
import com.moneymanager.support.factory.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.repository<br>
 * 파일이름       : MemberDetailRepositoryIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-12<br>
 * 역할              : MemberDetailRepository 통합 테스트
 * </p>
 */
@Transactional
@DisplayName("MemberDetailRepository 통합 테스트")
class MemberDetailRepositoryIT extends RepositoryIntegrationTest {

	@Autowired
	private MemberDetailRepository target;

	@Autowired
	private PasswordEncoder encoder;

	@Autowired
	private MemberRepository memberRepository;

	@Nested
	@DisplayName("회원 저장할 때")
	class InsertMember {

		Member member;

		@BeforeEach
		void setUp() {
			TestDataFactory factory = new TestDataFactory(encoder);

			member = factory.createMember();

			memberRepository.insert(member);
		}

		@Nested
		@DisplayName("정상적인 정보인 경우")
		class Success {
			
			@Test
			@DisplayName("필수 컬럼만 있어도 회원정보가 저장된다.")
			void savesWhenRequiredColumnGiven() {
				//given
				MemberDetail memberDetail = MemberDetail.create(member.getId(), Gender.MALE);
				
				//when
				target.insert(memberDetail);
				
				//then
				MemberDetail savedDetail = jdbcTemplate.queryForObject(
						"SELECT * FROM tb_member_detail WHERE member_id = :id",
						new MapSqlParameterSource("id", member.getId()),
						new MemberDetailRowMapper()
				);

				assertThat(savedDetail).isNotNull();

				assertThat(savedDetail.getMemberId()).isEqualTo(member.getId());
				assertThat(savedDetail.getGender()).isSameAs(Gender.MALE);
			}

			@Test
			@DisplayName("선택 컬럼이 없으면 기본값으로 저장된다.")
			void savesDefaultValue_whenOptionalColumnNotGiven() {
				//given
				MemberDetail memberDetail = MemberDetail.create(member.getId(), Gender.NORMAL);

				//when
				target.insert(memberDetail);

				//then
				MemberDetail savedDetail = jdbcTemplate.queryForObject(
						"SELECT * FROM tb_member_detail WHERE member_id = :id",
						new MapSqlParameterSource("id", member.getId()),
						new MemberDetailRowMapper()
				);

				assertThat(savedDetail).isNotNull();

				assertThat(savedDetail.getPoint()).isZero();
				assertThat(savedDetail.getConsecutiveDays()).isZero();
				assertThat(savedDetail.getImageLimit()).isZero();
				assertThat(savedDetail.getLoginFailCount()).isZero();

				assertThat(savedDetail.getLoginAt()).isNull();
			}

		}

		@Nested
		@DisplayName("ForeignKey 제약조건인 경우")
		class FkConstraint {

			@Test
			@DisplayName("저장된 회원 ID가 아니라면 예외가 발생한다.")
			void throwsException_whenIdDoesNotExist() {
				//given
				MemberDetail memberDetail = MemberDetail.create("no-member", Gender.MALE);

				//when
				assertThatCode(() -> target.insert(memberDetail))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("FK_MEMBER_DETAIL_MEMBER");
			}

		}

		@Nested
		@DisplayName("CHECK 제약조건인 경우")
		class CheckConstraint {

			MapSqlParameterSource params;
			String sql = """
						INSERT INTO tb_member_detail (member_id, gender)
							VALUES (:id, :gender)
						""";

			@ParameterizedTest
			@ValueSource(strings = {"n", "A"})
			@DisplayName("유효하지 않은 성별이면 예외가 발생한다.")
			void throwsException_whenGenderDoesNotExist(String gender) {
				//given
				params = new MapSqlParameterSource();
				params.addValue("id", member.getId());
				params.addValue("gender", gender);
				
				//when
				assertThatCode(() -> jdbcTemplate.update(sql, params))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("CHK_MEMBER_DETAIL_GENDER");
			}

			@Test
			@DisplayName("포인트가 음수라면 예외가 발생한다.")
			void throwsException_whenPointIsNegative() {
				//given
				String sql = """
						INSERT INTO tb_member_detail (member_id, point)
							VALUES (:id, :point)
						""";

				//given
				params = new MapSqlParameterSource();
				params.addValue("id", member.getId());
				params.addValue("point", -1);

				//when
				assertThatCode(() -> jdbcTemplate.update(sql, params))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("CHK_MEMBER_DETAIL_POINT");
			}

			@Test
			@DisplayName("출석일이 음수라면 예외가 발생한다.")
			void throwsException_whenDayIsNegative() {
				//given
				String sql = """
						INSERT INTO tb_member_detail (member_id, consecutive_days)
							VALUES (:id, :days)
						""";

				//given
				params = new MapSqlParameterSource();
				params.addValue("id", member.getId());
				params.addValue("days", -1);

				//when
				assertThatCode(() -> jdbcTemplate.update(sql, params))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("CHK_MEMBER_DETAIL_CONSECUTIVE_DAYS");
			}
			
			@ParameterizedTest
			@ValueSource(ints = {-1, 4, 5})
			@DisplayName("범위가 벗어난 등록 가능 수면 예외가 발생한다.")
			void throwsException_whenLimitOutOfRange(Integer value) {
				//given
				String sql = """
						INSERT INTO tb_member_detail (member_id, image_limit)
							VALUES (:id, :limit)
						""";

				//given
				params = new MapSqlParameterSource();
				params.addValue("id", member.getId());
				params.addValue("limit", value);

				//when
				assertThatCode(() -> jdbcTemplate.update(sql, params))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("CHK_MEMBER_DETAIL_IMAGE_LIMIT");
			}

			@ParameterizedTest
			@ValueSource(ints = {-1, 4, 5})
			@DisplayName("범위가 벗어난 로그인 시도 수면 예외가 발생한다.")
			void throwsException_whenLoginFailOutOfRange(Integer value) {
				//given
				String sql = """
						INSERT INTO tb_member_detail (member_id, login_fail_count)
							VALUES (:id, :count)
						""";

				//given
				params = new MapSqlParameterSource();
				params.addValue("id", member.getId());
				params.addValue("count", value);

				//when
				assertThatCode(() -> jdbcTemplate.update(sql, params))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("CHK_MEMBER_DETAIL_LOGIN");
			}

		}

	}

}