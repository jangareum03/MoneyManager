package com.moneymanager.member.service.application;

import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.EmailCodeVerificationRequest;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.member.service.email.generator.EmailVerificationCodeGenerator;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.member.service.email.sender.EmailSender;
import com.moneymanager.member.service.email.validation.EmailAuthValidator;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberTestData;
import io.lettuce.core.RedisConnectionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;

import static com.moneymanager.global.enums.ErrorCode.API_ERROR;
import static com.moneymanager.global.enums.ErrorCode.MISMATCH;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.*;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberEmailServiceTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-19<br>
 * 역할              : MemberEmailService 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("회원 이메일 인증 흐름 테스트")
class MemberEmailServiceTest {

	private final String email = MemberTestData.DEFAULT_EMAIL;
	private final EmailSendRequest request = new EmailSendRequest(email);

	@Mock
	private EmailSender emailSender;

	@Mock
	private EmailAuthValidator authValidator;

	@Mock
	private EmailVerificationRedisService redisService;

	@Mock
	private EmailVerificationCodeGenerator codeGenerator;

	@InjectMocks
	private MemberEmailService target;

	@Nested
	@DisplayName("이메일 인증 요청 메서드는")
	class VerificationEmail {

		String code = "123456";

		@BeforeEach
		void setUp() {
			given(codeGenerator.generate())
					.willReturn(code);
		}
		
		@Test
		@DisplayName("정상적으로 요청이 처리된다.")
		void processSuccessfully() {
			//when
			assertThatCode(() -> target.processEmailVerification(request))
					.doesNotThrowAnyException();
			
			//then
			InOrder order = inOrder(emailSender, redisService, codeGenerator);

			order.verify(codeGenerator).generate();
			order.verify(redisService).incrementSendCount(email);
			order.verify(emailSender).sendVerificationCode(eq(email), eq(code));

			verify(redisService, never()).decrementSendCount(email);
		}
		
		@Test
		@DisplayName("발송 횟수 증가에 실패하면 이메일 발송을 하지 않는다.")
		void doesNotProcess_whenRedisCallsFails() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;

			willThrow(
					new RedisConnectionException("Redis 연결 실패")
			)
					.given(redisService)
					.incrementSendCount(email);
			
			//when
			assertThatCode(() -> target.processEmailVerification(request))
					.isInstanceOf(RedisConnectionException.class);
			
			//then
			verify(emailSender, never()).sendVerificationCode(eq(email), anyString());
		}
		
		@Test
		@DisplayName("이메일 발송 실패하면 발송 횟수 차감을 수행한다.")
		void performsDecrement_whenSendFails() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;

			willThrow(
					new MailSendException("이메일 전송 실패")
			)
					.given(emailSender)
					.sendVerificationCode(eq(email), anyString());

			//when
			Throwable throwable = catchThrowable(() -> target.processEmailVerification(request));
			
			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(API_ERROR)
					.hasMessageKey("error.member.email.send");

			verify(redisService).decrementSendCount(email);
		}

		@Test
		@DisplayName("발송 횟수 차감 실패하면 예외가 발생한다.")
		void throwsException_whenDecrementFails() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;

			willThrow(
					new MailSendException("이메일 전송 실패")
			)
					.given(emailSender)
					.sendVerificationCode(eq(email), anyString());

			willThrow(new RuntimeException("Redis 저장 실패"))
					.given(redisService)
					.decrementSendCount(email);

			//when
			Throwable throwable = catchThrowable(() -> target.processEmailVerification(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(API_ERROR)
					.hasMessageKey("error.member.email.send");
		}
		
	}

	@Nested
	@DisplayName("이메일 인증번호 검증 메서드는")
	class VerificationEmailCode {
		
		@Test
		@DisplayName("인증번호가 일치하지 않으면 Redis에서 키 삭제를 실행하지 않는다.")
		void doesNotDelete_whenCodeDoesNotMatch() {
			//given
			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(MemberTestData.DEFAULT_EMAIL, "123456");

			willThrow(
				new ApplicationException(MISMATCH, "error.member.emailCode.mismatch")
			).given(authValidator)
					.validateEmailCode(request.email(), request.code());

			//when
			assertThatCode(() -> target.verifyEmailCode(request))
					.isInstanceOf(ApplicationException.class);
			
			//then
			verify(authValidator).validateEmailCode(request.email(), request.code());
			verify(redisService, never()).deleteCodeKey(request.email());
		}

		@Test
		@DisplayName("인증번호가 일치하면 Redis에서 키 삭제를 실행한다.")
		void deleteKey_whenCodeMatches() {
			//given
			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(MemberTestData.DEFAULT_EMAIL, "123456");

			//when
			assertThatCode(() -> target.verifyEmailCode(request))
					.doesNotThrowAnyException();

			//then
			verify(authValidator).validateEmailCode(request.email(), request.code());
			verify(redisService).deleteCodeKey(request.email());
		}
		
	}
	
}