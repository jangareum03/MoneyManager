package com.moneymanager.member.service.email.redis;

import com.moneymanager.support.RedisIntegrationTest;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;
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
@DisplayName("이메일 인증 데이터 Redis 관리 테스트")
class EmailVerificationRedisServiceIT extends RedisIntegrationTest {

	@Autowired
	private EmailVerificationRedisService target;

	private final String email = MemberTestData.DEFAULT_EMAIL;

	@Nested
	@DisplayName("인증코드 저장 메서드는")
	class SaveCode {

		String key = "email:verification:code:" + email;

		@BeforeEach
		void setUp() {
			redisTemplate.delete(key);
		}

		@Test
		@DisplayName("인증코드를 해시값으로 저장한다.")
		void savesHashCode_whenRequestIsValid() {
			//given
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
			String code = "123456";

			target.saveVerificationCode(email, code);

			//when
			Long result = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);

			//then
			assertThat(result).isBetween(1L, 1000L);
		}

	}

	@Nested
	@DisplayName("인증토큰 저장 메서드는")
	class SaveToken {

		String key = "email:verification:token:" + email;

		@BeforeEach
		void setUp() {
			redisTemplate.delete(key);
		}

		@Test
		@DisplayName("인증토큰을 해시값으로 저장한다.")
		void savesHashToken_whenRequestIsValid() {
			//when
			target.saveVerificationToken(email);

			//then
			String savedToken = redisTemplate.opsForValue().get(key);

			assertThat(savedToken)
					.isNotNull()
					.hasSize(43);
		}

		@Test
		@DisplayName("저장된 인증토큰 만료 시간은 설정값으로 설정된다.")
		void expiresDuration_whenSavedToken() {
			//given
			target.saveVerificationToken(email);

			//when
			Long result = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);

			//then
			assertThat(result).isBetween(1L, 60000L);
		}

	}

	@Nested
	@DisplayName("발송 횟수 증가 메서드는")
	class Increment {

		String sendKey = "email:verification:send:" + email;

		@BeforeEach
		void setUp() {
			redisTemplate.delete(sendKey);
		}

		@Test
		@DisplayName("최초 저장은 만료시간을 설정하여 저장한다.")
		void savesTTL_whenFirstSaved() {
			//when
			target.incrementSendCount(email);

			//then: 만료시간과 횟수 확인
			Long count = Long.valueOf(Objects.requireNonNull(redisTemplate.opsForValue().get(sendKey)));
			assertThat(count).isEqualTo(1);

			Long ttl = redisTemplate.getExpire(sendKey, TimeUnit.SECONDS);
			assertThat(ttl).isBetween(1L, 1000L);
		}

		@Test
		@DisplayName("최대 횟수 초과하면 block값으로 저장한다.")
		void savesBlock_whenLimitIsExceeded() {
			//given
			String blockKey = "email:verification:block:" + email;

			//when
			target.incrementSendCount(email);
			target.incrementSendCount(email);

			//then
			Long count = Long.valueOf(Objects.requireNonNull(redisTemplate.opsForValue().get(sendKey)));
			assertThat(count).isEqualTo(2);

			assertThat(redisTemplate.opsForValue().get(blockKey))
					.isNotNull()
					.isEqualTo("BLOCKED");
		}

		@Test
		@DisplayName("최대 횟수 초과하면 발송 횟수를 삭제한다.")
		void deleteSendKey_whenLimitIsExceeded() {
			//when
			target.incrementSendCount(email);
			target.incrementSendCount(email);

			//then
			assertThat(redisTemplate.opsForValue().get(sendKey)).isNull();
		}

	}

	@Nested
	@DisplayName("인증코드 조회 메서드는")
	class Get {

		String code = "123456";
		String key = "email:verification:code:" + email;

		@BeforeEach
		void setUp() {
			target.saveVerificationCode(email, code);
		}

		@AfterEach
		void tearDown() {
			redisTemplate.delete(key);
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


	@Nested
	@DisplayName("인증토큰 조회 메서드는")
	class existsToken {

		@AfterEach
		void tearDown() {
			target.deleteVerificationToken(email);
		}

		@Test
		@DisplayName("이메일에 해당하는 토큰이 존재하면 true를 반환한다.")
		void returnsTrue_whenTokenExist() {
			//given
			target.saveVerificationToken(email);

			//when
			boolean result = target.existsVerificationToken(email);

			//then
			assertThat(result).isTrue();
		}

		@Test
		@DisplayName("만료시간이 지나면 false를 반환한다.")
		void returnsFalse_whenExpirePassed() throws InterruptedException {
			//given: 만료시간 지난 후 조회한다.
			target.saveVerificationToken(email);

			assertThat(target.existsVerificationToken(email)).isTrue();

			Thread.sleep(3000L);

			//when
			boolean result =  target.existsVerificationToken(email);

			//then
			assertThat(result).isFalse();
		}

		@Test
		@DisplayName("이메일에 해당하는 토큰이 존재하지 않으면 false를 반환한다.")
		void returnsFalse_whenTokenDoesNotExist() {
			//given
			target.saveVerificationToken(email);

			//when
			boolean result = target.existsVerificationToken("hong123@test.com");

			//then
			assertThat(result).isFalse();
		}

	}

}