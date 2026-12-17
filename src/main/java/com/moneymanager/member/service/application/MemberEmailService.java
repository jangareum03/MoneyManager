package com.moneymanager.member.service.application;

import com.moneymanager.global.annotation.WorkLog;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.EmailCodeVerificationRequest;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.member.service.email.generator.EmailVerificationCodeGenerator;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.member.service.email.sender.EmailSender;
import com.moneymanager.member.service.email.validation.EmailAuthValidator;
import com.sun.mail.smtp.SMTPAddressFailedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.stereotype.Service;

import java.util.Map;

import static com.moneymanager.global.enums.ErrorCode.API_ERROR;
import static com.moneymanager.global.enums.ErrorCode.API_REJECTED;
import static com.moneymanager.global.util.PersonalInfoMasker.maskEmail;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberEmailService<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-18<br>
 * 역할              : 회원 이메일 인증 관련된 수행 흐름을 관리
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberEmailService {

	private final EmailSender emailSender;
	private final EmailAuthValidator authValidator;
	private final EmailVerificationRedisService redisService;
	private final EmailVerificationCodeGenerator codeGenerator;

	@WorkLog("이메일 인증 요청")
	public void processEmailVerification(EmailSendRequest request) {
		String email = request.email();

		//코드 생성 및 저장
		String code = codeGenerator.generate();
		redisService.saveVerificationCode(email, code);

		//발송 횟수 증가
		redisService.incrementSendCount(email);

		try{
			//이메일 발송
			sendEmail(email, code);
		} catch (ApplicationException e) {
			try{
				redisService.decrementSendCount(email);
			}catch (Exception ex){
				log.error("이메일 발송 횟수 차감 실패 - email={}, reason={}", maskEmail(email), ex.getMessage());

				e.addSuppressed(ex);
			}

			throw e;
		}
	}

	private void sendEmail(String email, String code) {
		try{
			//이메일 발송
			emailSender.sendVerificationCode(email, code);
		}catch (MailAuthenticationException e) {
			throw new ApplicationException(API_ERROR, "error.member.email.send", e);
		}
		catch (MailSendException e) {

			Map<Object, Exception> failedMessages = e.getFailedMessages();

			for (Exception exception : failedMessages.values()) {
				if (exception instanceof SMTPAddressFailedException) {
					throw new ApplicationException(API_REJECTED, "error.member.email.unavailable");
				}
			}

			throw new ApplicationException(API_ERROR, "error.member.email.send", e);
		}
	}

	@WorkLog("이메일 인증번호 검증 요청")
	public void verifyEmailCode(EmailCodeVerificationRequest request) {
		//인증번호 일치 확인
		authValidator.validateEmailCode(request.email(), request.code());

		//인증번호 삭제
		redisService.deleteCodeKey(request.email());

		//인증성공 토큰 발급
		redisService.saveVerificationToken(request.email());
	}

}