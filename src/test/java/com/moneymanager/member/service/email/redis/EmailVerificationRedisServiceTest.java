package com.moneymanager.member.service.email.redis;

import com.moneymanager.global.properties.RedisVerificationProperties;
import com.moneymanager.global.util.HmacGenerator;
import com.moneymanager.member.repository.RedisRepository;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static com.moneymanager.global.enums.ErrorCode.LIMIT_EXCEEDED;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;


/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.redis<br>
 * 파일이름       : EmailVerificationRedisServiceTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : EmailVerificationRedisService 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailVerificationRedisService 테스트")
class EmailVerificationRedisServiceTest {

	private final static String PREFIX_KEY = "email:verification:";

	@Mock
	private HmacGenerator  hmacGenerator;

	@Mock
	private RedisRepository redisRepository;

	@Mock
	private RedisVerificationProperties redisVerificationProperties;

	@InjectMocks
	private EmailVerificationRedisService target;

	@Nested
	@DisplayName("인증번호 저장 메서드는")
	class Save {
		
		@Test
		@DisplayName("인증코드를 HMAC 해싱하여 Redis에 저장한다.")
		void saveCode() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String code = "123456";
			String hashCode = "hash-123456";

			String key = PREFIX_KEY.concat("code:"+email);

			RedisVerificationProperties.Expiration expiration
					= mock(RedisVerificationProperties.Expiration.class);

			given(hmacGenerator.generate(code))
					.willReturn(hashCode);

			given(redisVerificationProperties.getExpiration())
				.willReturn(expiration);

			given(expiration.getCode())
					.willReturn(Duration.ofMinutes(10));

			//when
			target.saveVerificationCode(email, code);
			
			//then
			verify(hmacGenerator).generate(code);
			verify(redisRepository).save(key, hashCode, Duration.ofMinutes(10));
		}
		
	}

	@Nested
	@DisplayName("전송 횟수 증가 메서드는")
	class Increment {

		String email = MemberTestData.DEFAULT_EMAIL;
		String sendKey = PREFIX_KEY.concat("send:"+email);

		RedisVerificationProperties.Expiration expiration;
		RedisVerificationProperties.Limit limit;

		@BeforeEach
		void setUp() {
			expiration = mock(RedisVerificationProperties.Expiration.class);
			limit = mock(RedisVerificationProperties.Limit.class);

			given(redisVerificationProperties.getExpiration())
					.willReturn(expiration);

			given(expiration.getSend())
					.willReturn(Duration.ofMinutes(10));

			given(redisVerificationProperties.getLimit())
					.willReturn(limit);

			given(limit.getMax())
					.willReturn(3);
		}

		@Test
		@DisplayName("처음 증가라면 저장할 때 TTL을 설정한다.")
		void savesKeyAndTtl_whenFirstSaved() {
			//given
			given(redisRepository.increment(sendKey))
					.willReturn(1L);

			//when
			target.incrementSendCount(email);

			//then
			verify(redisRepository).setExpire(sendKey, Duration.ofMinutes(10));
			verify(redisRepository, never()).save(anyString(), anyString(), any());
		}

		@Test
		@DisplayName("최초가 아니라면 TTL을 설정하지 않는다.")
		void doesNothing_whenIsAlreadySaved() {
			//given
			given(redisRepository.increment(sendKey))
					.willReturn(2L);

			//when
			target.incrementSendCount(email);

			//then
			verify(redisRepository, never()).setExpire(sendKey, Duration.ofMinutes(10));
		}

		@Test
		@DisplayName("최대 인증시도 초과하면 block 키를 저장한다.")
		void savesBlockKey_whenRetryLimitIsExceeded() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String key = PREFIX_KEY.concat("block:"+email);

			given(redisRepository.increment(sendKey))
					.willReturn(4L);

			given(expiration.getBlock())
					.willReturn(Duration.ofMinutes(5));

			//when
			assertThatThrownBy(() -> target.incrementSendCount(email));

			//then
			verify(redisRepository).save(key, "BLOCKED", Duration.ofMinutes(5));
			verify(redisRepository, never()).setExpire(anyString(), eq(Duration.ofMinutes(10)));
		}

		@Test
		@DisplayName("최대 인증시도 초과하면 예외가 발생한다.")
		void throwsException_whenRetryLimitIsExceeded() {
			//given
			given(redisRepository.increment(sendKey))
					.willReturn(4L);

			given(expiration.getBlock())
					.willReturn(Duration.ofMinutes(5));

			//when
			Throwable throwable = catchThrowable(() -> target.incrementSendCount(email));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(LIMIT_EXCEEDED)
					.hasMessageKey("error.member.email.exceed");
		}

	}

	@Nested
	@DisplayName("전송 횟수 차감 메서드는")
	class Decrement {
		
		@Test
		@DisplayName("키가 존재하면 차감한다.")
		void decrementCount_whenKeyExist() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String key = PREFIX_KEY.concat("count:"+email);
			
			given(redisRepository.exists(key))
					.willReturn(true);
			
			//when
			target.decrementSendCount(email);
			
			//then
			verify(redisRepository).decrement(key);
		}
		
		@Test
		@DisplayName("키가 존재하지 않으면 차감하지 않는다.")
		void doesNotDecrement_whenKeyDoesNotExist() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String key = PREFIX_KEY.concat("count:"+email);

			given(redisRepository.exists(key))
					.willReturn(false);
			
			//when
			target.decrementSendCount(email);
			
			//then
			verify(redisRepository, never()).decrement(key);
		}

	}
	
	@Nested
	@DisplayName("인증번호 조회 메서드는")
	class GetCode {
		
		@Test
		@DisplayName("Redis에 인증번호가 존재하면 인증번호를 반환한다.")
		void returnsCode_whenEmailExist() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String expectedCode  = "123456";

			String key = PREFIX_KEY.concat("code:"+email);

			given(redisRepository.getValue(key))
					.willReturn(expectedCode);

			//when
			String result = target.getVerificationCode(email);
			
			//then
			assertThat(result).isEqualTo(expectedCode);
		}
		
		@Test
		@DisplayName("Redis에 인증번호가 존재하지 않으면 null을 반환한다.")
		void returnsNull_whenEmailDoesNotExist() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String key = PREFIX_KEY.concat("code:"+email);

			given(redisRepository.getValue(key))
					.willReturn(null);

			//when
			String result = target.getVerificationCode(email);

			//then
			assertThat(result).isNull();
		}
		
	}

}