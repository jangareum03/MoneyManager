package com.moneymanager.member.controller.api;

import com.moneymanager.global.annotation.ApiController;
import com.moneymanager.global.dto.ApiResponse;
import com.moneymanager.member.domain.dto.request.EmailCodeVerificationRequest;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.member.service.application.MemberEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.controller.api<br>
 * 파일이름       : EmailVerificationApiController<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : 이메일 인증 요청을 처리하는 API 컨트롤러
 * </p>
 */
@ApiController
@RequiredArgsConstructor
@RequestMapping("/api/email-verifications")
public class EmailVerificationApiController {

	private final MemberEmailService memberEmailService;

	@PostMapping
	public ResponseEntity<ApiResponse<Void>> sendCode(@RequestBody EmailSendRequest request) {
		memberEmailService.processEmailVerification(request);

		return ResponseEntity.ok(
				ApiResponse.success("success.member.emailSend", null)
		);
	}

	@PostMapping("/confirmations")
	public ResponseEntity<ApiResponse<Void>> verifyCode(@RequestBody EmailCodeVerificationRequest request) {
		memberEmailService.verifyEmailCode(request);

		return ResponseEntity.ok(
				ApiResponse.success("success.member.email", null)
		);
	}

}