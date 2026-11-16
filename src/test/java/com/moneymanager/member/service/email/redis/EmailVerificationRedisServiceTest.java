package com.moneymanager.member.service.email.redis;

import com.moneymanager.member.repository.RedisRepository;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;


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

	@Mock
	private RedisRepository redisRepository;

	@InjectMocks
	private EmailVerificationRedisService target;

	@Nested
	@DisplayName("인증번호 조회 메서드는")
	class GetCode {
		
		@Test
		@DisplayName("Redis에 인증번호가 존재하면 인증번호를 반환한다.")
		void returnsCode_whenEmailExist() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String expectedCode  = "123456";

			given(redisRepository.getValue("email:verification:" +email))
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

			given(redisRepository.getValue("email:verification:" + email))
					.willReturn(null);

			//when
			String result = target.getVerificationCode(email);

			//then
			assertThat(result).isNull();
		}
		
	}

}