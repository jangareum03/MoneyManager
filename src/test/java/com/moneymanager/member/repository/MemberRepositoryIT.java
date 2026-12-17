package com.moneymanager.member.repository;

import com.moneymanager.support.RepositoryIntegrationTest;
import com.moneymanager.support.data.MemberData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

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