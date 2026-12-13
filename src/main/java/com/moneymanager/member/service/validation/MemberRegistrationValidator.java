package com.moneymanager.member.service.validation;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.dto.FieldError;
import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.validation<br>
 * 파일이름       : MemberRegistrationValidator<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-13<br>
 * 역할              : 회원가입 정책 검증
 * </p>
 */
@Component
@RequiredArgsConstructor
public class MemberRegistrationValidator {

	private final MemberFieldValidator fieldValidator;
	private final MemberDuplicateValidator duplicateValidator;

	@WorkStep("회원가입 입력값 검증")
	public void validateSignup(MemberCreateRequest request) {
		List<FieldError> errors = new ArrayList<>();

		//필수값
		collectValidation(errors, "username", () -> validateUsername(request.username()));
		collectValidation(errors, "password", () -> fieldValidator.validatePassword(request.password()));
		collectValidation(errors, "name", () -> fieldValidator.validateName(request.name()));
		collectValidation(errors, "email", () -> validateEmail(request.email()));

		//선택값
		if(request.birth() != null) {
			collectValidation(errors, "birth", () -> fieldValidator.validateBirthDate(request.birth()));
		}

		if(!errors.isEmpty()){
			throw new ApplicationException(
					ErrorCode.REQUIRED_VALUE,
					"error.signup.validation",
					errors
			);
		}
	}

	private void validateUsername(String username) {
		fieldValidator.validateUsername(username);

		if(duplicateValidator.existsUsername(username)) {
			throw new ApplicationException(ErrorCode.DUPLICATE_DATA, "error.member.username.duplicate");
		}
	}

	private void validateEmail(String email) {
		fieldValidator.validateEmail(email);

		if(duplicateValidator.existsEmail(email)) {
			throw new ApplicationException(ErrorCode.DUPLICATE_DATA, "error.member.email.duplicate");
		}
	}

	private void collectValidation(List<FieldError> errors, String field, Runnable method) {
		try{
			method.run();
		}catch (ApplicationException e) {
			errors.add(new FieldError(field, e.getMessageKey()));
		}
	}

}