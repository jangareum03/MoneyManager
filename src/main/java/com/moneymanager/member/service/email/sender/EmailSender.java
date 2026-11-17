package com.moneymanager.member.service.email.sender;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.exceptions.TemplateEngineException;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import static com.moneymanager.global.enums.ErrorCode.INTERNAL_SERVER_ERROR;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.email.sender<br>
 * 파일이름       : EmailSender<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : 이메일 발송
 * </p>
 */
@Component
@RequiredArgsConstructor
public class EmailSender {

	private final JavaMailSender mailSender;
	private final SpringTemplateEngine templateEngine;

	@WorkStep("이메일 인증번호 전송")
	public void sendVerificationCode(String email, String code) {
		//타임리프 템플릿 String으로 변환
		Context context = new Context();
		context.setVariable("verificationCode", code);

		String html = templateEngine.process("mail/email-verification", context);

		//메일내용 설정
		MimeMessage message = mailSender.createMimeMessage();
		try{
			MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

			helper.setTo(email);	//수신 메일 주소
			helper.setSubject("[돈매니저] 이메일 인증번호를 보내드립니다.");	//메일 제목
			helper.setText(html, true);
		}catch(MessagingException | TemplateEngineException e) {
			throw new ApplicationException(INTERNAL_SERVER_ERROR, "error.member.email.send");
		}

		//이메일 발송
		mailSender.send(message);
	}

}