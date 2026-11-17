package com.moneymanager.member.service.email.sender;

import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.mail.Address;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;

import java.util.Properties;

import static com.moneymanager.global.enums.ErrorCode.INTERNAL_SERVER_ERROR;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.*;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.email.sender<br>
 * 파일이름       : EmailSenderTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : EmailSender 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailSender 단위 테스트")
class EmailSenderTest {

	@Mock
	private JavaMailSender mailSender;

	@Mock
	private SpringTemplateEngine templateEngine;

	@InjectMocks
	private EmailSender target;

	@BeforeEach
	void setUp() {
		MimeMessage message = new MimeMessage(Session.getDefaultInstance(new Properties()));

		given(mailSender.createMimeMessage())
				.willReturn(message);

		given(templateEngine.process(
				eq("mail/email-verification"),
				any(Context.class)
		))
				.willReturn("<html><body><span>123456</span></body></html>");
	}
	
	@Test
	@DisplayName("인증번호 이메일을 발송한다.")
	void sendsVerificationCode() throws MessagingException {
		//given
		String email = MemberTestData.DEFAULT_EMAIL;
		String code = "123456";

		//when
		target.sendVerificationCode(email, code);
		
		//then
		ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);

		verify(templateEngine).process(
				eq("mail/email-verification"),
				contextCaptor.capture()
		);

		//인증번호 포함 확인
		assertThat(contextCaptor.getValue().getVariable("verificationCode")).isEqualTo(code);

		//발송 여부
		ArgumentCaptor<MimeMessage> mimeCaptor = ArgumentCaptor.forClass(MimeMessage.class);

		verify(mailSender).send(mimeCaptor.capture());

		//메일내용 확인
		MimeMessage mimeMessage = mimeCaptor.getValue();

		//메일 수신자 확인
		assertThat(mimeMessage.getAllRecipients()).hasSize(1);
		assertThat(mimeMessage.getAllRecipients()[0].toString()).isEqualTo(email);

		//메일 제목 확인
		assertThat(mimeMessage.getSubject()).isEqualTo("[돈매니저] 이메일 인증번호를 보내드립니다.");
	}

	@Test
	@DisplayName("메일 내용 설정 중 문제가 발생하면 예외가 발생한다.")
	void throwsException_whenMimeMessageCreateFails() throws MessagingException {
		//given
		String email = MemberTestData.DEFAULT_EMAIL;
		String code = "123456";

		MimeMessage message = spy(
				new MimeMessage(Session.getInstance(new Properties()))
		);

		given(mailSender.createMimeMessage())
				.willReturn(message);

		willThrow(
				new MessagingException("메일 설정 실패")
		)
				.given(message)
				.setRecipients(
						eq(MimeMessage.RecipientType.TO),
						any(Address[].class)
				);
		
		//when
		Throwable throwable = catchThrowable(() -> target.sendVerificationCode(email, code));

		//then
		ApplicationExceptionAssert.assertThatApplicationException(throwable)
				.hasErrorCode(INTERNAL_SERVER_ERROR)
				.hasMessageKey("error.member.email.send");
	}
	
}