package com.moneymanager.member.service.application;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.MailSendException;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberEmailServiceIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-18<br>
 * 역할              : MemberEmailService 통합 테스트
 * </p>
 */
@SpringBootTest
@ActiveProfiles("dev")
class MemberEmailServiceIT {

	@Autowired
	private MemberEmailService target;

	private final EmailSendRequest request = new EmailSendRequest(MemberTestData.DEFAULT_EMAIL);
	private GreenMail greenMail;
	
	@Nested
	@DisplayName("메일 전송 성공 케이스")
	class SuccessSend {

		@BeforeEach
		void setUp() {
			greenMail = new GreenMail(ServerSetupTest.SMTP);

			greenMail.setUser(
					"test",
					"test"
			);

			greenMail.start();
		}

		@AfterEach
		void tearDown() {
			greenMail.stop();
		}

		@Test
		@DisplayName("이메일 주소로 메일 전송에 성공한다.")
		void send_whenAddressExist() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;

			//when
			assertThatCode(() -> target.processEmailVerification(request))
					.doesNotThrowAnyException();
		}

	}
	
	@Nested
	@DisplayName("SMTP 실패 케이스")
	class FailSmtp {

		@BeforeEach
		void setUp() {
			greenMail = new GreenMail(ServerSetupTest.SMTP);

			greenMail.setUser(
					"moneymanager@example.com",
					"manager",
					"manager123"
			);

			greenMail.start();
		}

		@AfterEach
		void tearDown() {
			greenMail.stop();
		}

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
			//given
			String email = MemberTestData.DEFAULT_EMAIL;

			//when
			Throwable throwable = catchThrowable(() -> target.processEmailVerification(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(ErrorCode.API_ERROR)
					.hasMessageKey("error.member.email.send");
		}

	}

}