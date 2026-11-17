package com.moneymanager.member.service.email.sender;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.spring5.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.email.sender<br>
 * 파일이름       : EmailSenderIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              :
 * </p>
 */
class EmailSenderIT {

	private GreenMail greenMail;
	private EmailSender target;

	@BeforeEach
	void setUp() {
		greenMail = new GreenMail(
			new ServerSetup(0, "127.0.0.1", ServerSetup.PROTOCOL_SMTP)
		);

		greenMail.start();

		//JavaMailSender 서렁
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

		mailSender.setHost("127.0.0.1");
		mailSender.setPort(greenMail.getSmtp().getPort());
		mailSender.setProtocol("smtp");
		mailSender.setDefaultEncoding("UTF-8");

		//타임리프 설정
		ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
		resolver.setPrefix("template/");
		resolver.setSuffix(".html");
		resolver.setTemplateMode("HTML5");
		resolver.setCharacterEncoding("UTF-8");

		SpringTemplateEngine templateEngine = new SpringTemplateEngine();
		templateEngine.setTemplateResolver(resolver);

		target = new EmailSender(mailSender, templateEngine);
	}

	@AfterEach
	void tearDown() {
		if(greenMail != null) {
			greenMail.stop();
		}
	}

	@Test
	@DisplayName("HTML 템플릿이 포함된 인증 이메일 발송한다.")
	void sendsCodeMail_whenHTMLGiven() throws MessagingException, IOException {
		//given
		String email = MemberTestData.DEFAULT_EMAIL;
		String code = "123456";
		
		//when
		target.sendVerificationCode(email, code);
		
		//then
		MimeMessage[] receivedMessages = greenMail.getReceivedMessages();

		assertThat(receivedMessages).hasSize(1);

		MimeMessage message = receivedMessages[0];

		//수신자 확인
		assertThat(message.getAllRecipients()[0].toString()).isEqualTo(email);

		//제목 확인
		assertThat(message.getSubject()).isEqualTo("[돈매니저] 이메일 인증번호를 보내드립니다.");

		//내용 확인
		assertThat(message.getContentType()).contains("text/html");
		assertThat((String) message.getContent()).contains(code);
	}

}