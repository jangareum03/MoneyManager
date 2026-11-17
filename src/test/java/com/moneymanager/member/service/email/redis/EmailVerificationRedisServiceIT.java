package com.moneymanager.member.service.email.redis;

import com.moneymanager.global.properties.VerificationCodeProperties;
import com.moneymanager.support.RedisIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;


/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.email.redis<br>
 * 파일이름       : EmailVerificationRedisServiceIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : EmailVerificationRedisService 통합 테스트
 * </p>
 */
@DisplayName("EmailVerificationRedisService 테스트")
class EmailVerificationRedisServiceIT extends RedisIntegrationTest {

	@Autowired
	private EmailVerificationRedisService target;

	@Autowired
	private VerificationCodeProperties codeProperties;

	@Nested
	@DisplayName("Redis 인증코드 저장 메서드는")
	class Save {

		@BeforeEach
		void setUp() {
			redisTemplate.delete("email:verification:test@example.com");
		}

		@Test
		@DisplayName("인증코드를 해시값으로 저장한다.")
		void savesHashCode_whenRequestIsValid() {
			//given
			String email = "test@example.com";
			String code = "123456";

			//when
			target.saveVerificationCode(email, code);

			//then
			String savedCode = target.getVerificationCode(email);

			assertThat(savedCode)
					.isNotNull()
					.isNotEqualTo(code);
		}
		
		@Test
		@DisplayName("저장된 인증코드 만료 시간은 설정값으로 설정된다.")
		void expiresDuration_whenSavedCode() {
			//given
			String email = "test@example.com";
			String code = "123456";

			target.saveVerificationCode(email, code);
			
			//when
			Long result = redisTemplate.getExpire("email:verification:" +email, TimeUnit.MILLISECONDS);

			//then
			assertThat(result).isBetween(1L, 1000L);
		}

	}

	@Nested
	@DisplayName("Redis 인증코드 조회 메서드는")
	class Get {

		String email = "test@example.com";
		String code = "123456";

		@BeforeEach
		void setUp() {
			target.saveVerificationCode(email, code);
		}

		@Test
		@DisplayName("이메일이 존재하면 해시된 인증코드를 반환한다.")
		void returnsHashCode_whenEmailIsExist() {
			//when
			String result =  target.getVerificationCode(email);

			//then
			assertThat(result)
					.isNotNull()
					.isNotEqualTo(code);
		}

		@Test
		@DisplayName("이메일이 존재하지 않으면 null을 반환한다.")
		void returnsNull_whenEmailDoesNotExist() {
			//given:
			String email = "noExist@example.com";

			//when
			String result = target.getVerificationCode(email);

			//then
			assertThat(result).isNull();
		}

		@Test
		@DisplayName("만료시간이 지나면 null을 반환한다.")
		void returnsNull_whenExpirePassed() throws InterruptedException {
			//given: 만료시간 지난 후 조회한다.
			Thread.sleep(1500L);

			//when
			String result =  target.getVerificationCode(email);

			//then
			assertThat(result).isNull();
		}

	}

}