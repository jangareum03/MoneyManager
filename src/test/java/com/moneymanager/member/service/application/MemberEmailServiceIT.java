package com.moneymanager.member.service.application;

import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.EmailCodeVerificationRequest;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.RedisIntegrationTest;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;


import static org.assertj.core.api.Assertions.*;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberEmailServiceIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-18<br>
 * 역할              : MemberEmailService 통합 테스트
 * </p>
 */
class MemberEmailServiceIT extends RedisIntegrationTest {

	@Autowired
	private MemberEmailService target;

	@Autowired
	private EmailVerificationRedisService redisService;

	@RegisterExtension
	static final GreenMailExtension greenMail =
			new GreenMailExtension(ServerSetupTest.SMTP)
					.withConfiguration(
							GreenMailConfiguration.aConfig()
									.withUser("test@test.com", "test1234")
					);
	
	@Nested
	@DisplayName("이메일 전송 메서드는")
	class VerifyEmail {

		private final EmailSendRequest request = new EmailSendRequest(MemberTestData.DEFAULT_EMAIL);

		@Nested
		@DisplayName("메일 전송 성공 케이스")
		class SuccessSend {

			@AfterEach
			void tearDown() {
				redisService.deleteCodeKey(MemberTestData.DEFAULT_EMAIL);
			}

			@Test
			@DisplayName("이메일 주소로 메일 전송에 성공한다.")
			void send_whenAddressExist() {
				//when
				assertThatCode(() -> target.processEmailVerification(request))
						.doesNotThrowAnyException();
			}

		}

		@Disabled
		@Nested
		@DisplayName("SMTP 실패 케이스")
		class FailSmtp {

			@Test
			@DisplayName("SMTP 서버 연결 실패하면 예외가 발생한다.")
			void throwsException_whenSmtpConnectionFails() {
				//when
				assertThatCode(() -> target.processEmailVerification(request))
						.isInstanceOf(MailSendException.class);
			}

			@Test
			@DisplayName("SMTP 인증에 실패하면 예외가 발생한다.")
			void throwsException_whenSmtpAuthFails() {
				//when
				Throwable throwable = catchThrowable(() -> target.processEmailVerification(request));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(ErrorCode.API_ERROR)
						.hasMessageKey("error.member.email.send");
			}

		}
	}

	@Nested
	@DisplayName("인증번호 검증 메서드는")
	class VerificationEmailCode {

		@Test
		@DisplayName("인증번호 검증 성공 시 Redis 키를 삭제한다.")
		void deleteRedisKey_successfully() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String code = "123456";

			redisService.saveVerificationCode(email, code);

			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(email, code);

			//when
			target.verifyEmailCode(request);

			//then
			assertThat(redisService.getVerificationCode(email)).isNull();
		}

		@Test
		@DisplayName("인증번호 검증 성공 시 인증토큰을 Redis에 저장한다.")
		void savesRedisKey_successfully() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String code = "123456";

			redisService.saveVerificationCode(email, code);

			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(email, code);

			//when
			target.verifyEmailCode(request);

			//then
			assertThat(redisService.getVerificationCode(email)).isNull();
			assertThat(redisRepository.getValue("email:verification:token:" + email)).isNotNull();
		}
		
		@Test
		@DisplayName("인증번호 검증 샐피 시 Redis 인증번호를 유지한다.")
		void verifyEmailCode_fail() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;
			String code = "123456";

			redisService.saveVerificationCode(email, code);

			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(email, "000000");

			//when
			assertThatCode(() -> target.verifyEmailCode(request))
					.isInstanceOf(ApplicationException.class);

			//then
			assertThat(redisService.getVerificationCode(email))
					.isNotNull()
					.isNotEqualTo(code);
		}

	}
}