package com.moneymanager.member.repository;

import com.moneymanager.member.entity.Member;
import com.moneymanager.member.enums.MemberRole;
import com.moneymanager.member.enums.MemberStatus;
import com.moneymanager.member.enums.MemberType;
import com.moneymanager.member.repository.mapper.MemberRowMapper;
import com.moneymanager.support.RepositoryIntegrationTest;
import com.moneymanager.support.data.MemberData;
import com.moneymanager.support.factory.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.repository<br>
 * 파일이름       : MemberRepositoryIT<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-09-22<br>
 * 역할             : MemberRepository 통합 테스트
 * </p>
 */
@Transactional
@DisplayName("MemberRepository 테스트")
@Sql(scripts = {
        "/sql/clear-test.sql",
        "/sql/member-test-data.sql"
})
class MemberRepositoryIT extends RepositoryIntegrationTest {

    @Autowired
    private MemberRepository target;

    @Autowired
    private PasswordEncoder encoder;

    @Nested
    @DisplayName("회원 저장할 때")
    class InsertMember {
        TestDataFactory factory = new TestDataFactory(encoder);

		@Nested
		@DisplayName("정상적인 정보인 경우")
		class Success {

			@Test
			@DisplayName("필수 컬럼만 있어도 회원정보가 저장된다.")
			void saves_whenRequiredColumnGiven() {
				//given
				Member member = factory.createMember();

				//when
				target.insert(member);

				//then
				Member savedMember =jdbcTemplate.queryForObject(
						"SELECT * FROM tb_member WHERE id = :id",
						new MapSqlParameterSource("id", member.getId()),
						new MemberRowMapper()
				);

				assertThat(savedMember).isNotNull();

				assertThat(savedMember.getId()).isEqualTo(member.getId());
				assertThat(savedMember.getMemberNum()).isEqualTo(member.getMemberNum());
				assertThat(savedMember.getUserName()).isEqualTo(member.getUserName());
				assertThat(savedMember.getPassword()).isEqualTo(member.getPassword());
				assertThat(savedMember.getEmail()).isEqualTo(member.getEmail());

				assertThat(savedMember.getBirthDate()).isNull();
			}

			@Test
			@DisplayName("선택 컬럼까지 있으면 회원정보가 저장된다.")
			void saves_whenOptionalColumnGiven() {
				//given
				TestDataFactory factory = new TestDataFactory(encoder);

				Member member = factory.createMember("19910101");

				//when
				target.insert(member);

				//then
				Member savedMember =jdbcTemplate.queryForObject(
						"SELECT * FROM tb_member WHERE id = :id",
						new MapSqlParameterSource("id", member.getId()),
						new MemberRowMapper()
				);

				assertThat(savedMember).isNotNull();

				assertThat(savedMember.getBirthDate()).isEqualTo(member.getBirthDate());
			}

			@Test
			@DisplayName("선택 컬럼이 없으면 기본값으로 저장된다.")
			void savesDefaultValue_whenOptionalColumnNotGiven() {
				//given
				TestDataFactory factory = new TestDataFactory(encoder);

				Member member = factory.createMember();
				LocalDateTime before = LocalDateTime.now().minusSeconds(1);

				//when
				target.insert(member);

				//then
				Member savedMember =jdbcTemplate.queryForObject(
						"SELECT * FROM tb_member WHERE id = :id",
						new MapSqlParameterSource("id", member.getId()),
						new MemberRowMapper()
				);

				//then
				LocalDateTime after = LocalDateTime.now().plusSeconds(1);

				assertThat(savedMember).isNotNull();

				assertThat(savedMember.getType()).isSameAs(MemberType.COMMON);
				assertThat(savedMember.getStatus()).isSameAs(MemberStatus.ACTIVE);
				assertThat(savedMember.getRole()).isSameAs(MemberRole.USER);

				assertThat(savedMember.getCreatedAt()).isBetween(before, after);
			}

		}

        @Nested
        @DisplayName("NOT NULL 제약조건인 경우")
        class NotNullConstraint {

			MapSqlParameterSource params;
			String sql = """
						INSERT INTO tb_member (id, member_num, username, password, name, email)
							VALUES (:id, :number, :username, :password, :name, :email)
						""";

			@BeforeEach
			void setUp() {
				params = new MapSqlParameterSource();
			}

            @Test
            @DisplayName("ID가 NULL이면 예외가 발생한다.")
            void throwsException_whenIdIsNull() {
            	//give
				params.addValue("id", null);
				params.addValue("number", MemberData.NUMBER);
				params.addValue("username", MemberData.USERNAME);
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", MemberData.EMAIL);

				//when
                assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
                        .isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("ID");
            }

			@Test
			@DisplayName("MEMBER_NUM이 NULL이면 예외가 발생한다.")
			void throwsException_whenNumberIsNull() {
				//given
				params.addValue("id", MemberData.ID);
				params.addValue("number", null);
				params.addValue("username", MemberData.USERNAME);
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", MemberData.EMAIL);

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("MEMBER_NUM");
			}

			@Test
			@DisplayName("USERNAME이 NULL이면 예외가 발생한다.")
			void throwsException_whenUsernameIsNull() {
				//given
				params.addValue("id", MemberData.ID);
				params.addValue("number", MemberData.NUMBER);
				params.addValue("username", null);
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", MemberData.EMAIL);

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("USERNAME");
			}

			@Test
			@DisplayName("PASSWORD가 NULL이면 예외가 발생한다.")
			void throwsException_whenPasswordIsNull() {
				//given
				params.addValue("id", MemberData.ID);
				params.addValue("number", MemberData.NUMBER);
				params.addValue("username", MemberData.USERNAME);
				params.addValue("password", null);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", MemberData.EMAIL);

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("PASSWORD");
			}

			@Test
			@DisplayName("NAME이 NULL이면 예외가 발생한다.")
			void throwsException_whenNameIsNull() {
				//given
				params.addValue("id", MemberData.ID);
				params.addValue("number", MemberData.NUMBER);
				params.addValue("username", MemberData.USERNAME);
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", null);
				params.addValue("email", MemberData.EMAIL);

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("NAME");
			}

			@Test
			@DisplayName("EMAIL이 NULL이면 예외가 발생한다.")
			void throwsException_whenEmailIsNull() {
				//given
				params.addValue("id", MemberData.ID);
				params.addValue("number", MemberData.NUMBER);
				params.addValue("username", MemberData.USERNAME);
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", null);

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DataIntegrityViolationException.class)
						.hasMessageContaining("EMAIL");
			}

        }

		@Nested
		@DisplayName("UNIQUE 제약조건인 경우")
		class UniqueConstraint {

			MapSqlParameterSource params;
			String sql = """
						INSERT INTO tb_member (id, member_num, username, password, name, email)
							VALUES (:id, :number, :username, :password, :name, :email)
						""";

			@BeforeEach
			void setUp() {
				params = new MapSqlParameterSource();
				Member member = factory.createMember();

				target.insert(member);
			}

			@Test
			@DisplayName("ID가 중복이면 예외가 발생한다.")
			void throwsException_whenIdIsExist() {
				//given
				params.addValue("id", MemberData.ID);
				params.addValue("number", "new-number");
				params.addValue("username", "newTest");
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", "new123@example.com");

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DuplicateKeyException.class)
						.hasMessageContaining("PK_MEMBER");
			}

			@Test
			@DisplayName("NUMBER가 중복이면 예외가 발생한다.")
			void throwsException_whenNumberIsExist() {
				//given
				params.addValue("id", "new-id");
				params.addValue("number", MemberData.NUMBER);
				params.addValue("username", "newTest");
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", "new123@example.com");

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DuplicateKeyException.class)
						.hasMessageContaining("UK_MEMBER_NUMBER");
			}

			@Test
			@DisplayName("USERNAME이 중복이면 예외가 발생한다.")
			void throwsException_whenUsernameIsExist() {
				//given
				params.addValue("id", "new-id");
				params.addValue("number", "new-number");
				params.addValue("username", MemberData.USERNAME);
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", "new123@example.com");

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DuplicateKeyException.class)
						.hasMessageContaining("UK_MEMBER_USERNAME");
			}

			@Test
			@DisplayName("EMAIL이 중복이면 예외가 발생한다.")
			void throwsException_whenEmailIsExist() {
				//given
				params.addValue("id", "new-id");
				params.addValue("number", "new-number");
				params.addValue("username", "newTest");
				params.addValue("password", MemberData.PASSWORD);
				params.addValue("name", MemberData.NAME);
				params.addValue("email", MemberData.EMAIL);

				//when
				assertThatCode(() -> jdbcTemplate.update(
						sql,
						params
				))
						.isInstanceOf(DuplicateKeyException.class)
						.hasMessageContaining("UK_MEMBER_EMAIL");
			}

		}

    }

    @Nested
    @DisplayName("아이디 존재 여부 확인 메서드는")
    class ExistsUsernameTest {

        @Test
        @DisplayName("가입된 아이디면 true를 반환한다.")
        void returnsTrue_whenUsernameExist() {
        	//given
            String username = MemberData.USERNAME;

        	//when
            boolean result = target.existsByUsername(username);

        	//then
            assertThat(result).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"test", "test12", "no-username"})
        @DisplayName("가입된 아이디가 아니면 false를 반환한다.")
        void returnFalse_whenUsernameDoesNotExist(String username) {
            //when
            boolean result = target.existsByUsername(username);

            //then
            assertThat(result).isFalse();
        }

    }

    @Nested
    @DisplayName("이메일 존재 여부 메서드는")
    class ExistsEmailTest {

        @Test
        @DisplayName("가입된 이메일이면 true를 반환한다.")
        void returnsTrue_whenEmailExist() {
        	//given
            String email = MemberData.EMAIL;

        	//when
            boolean result = target.existsByEmail(email);

        	//then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("미가입된 이메일이면 false를 반환한다.")
        void returnFalse_whenEmailDoesNotExist() {
        	//given
            String email = "new123@test.com";

        	//when
            boolean result = target.existsByEmail(email);

        	//then
        	assertThat(result).isFalse();
        }

    }

    @Nested
    @DisplayName("이메일 존재 여부 메서드는")
    class ExistsEmailTest {

        @Test
        @DisplayName("가입된 이메일이면 1을 반환한다.")
        void returnsOne_whenEmailExist() {
        	//given
            String email = MemberTestData.DEFAULT_EMAIL;

        	//when
            Integer result = target.existsByEmail(email);

        	//then
            assertThat(result).isEqualTo(1);
        }

        @Test
        @DisplayName("미가입된 이메일이면 0을 반환한다.")
        void returnZero_whenEmailDoesNotExist() {
        	//given
            String email = "new123@test.com";

        	//when
            Integer result = target.existsByEmail(email);

        	//then
        	assertThat(result).isEqualTo(0);
        }

    }

}