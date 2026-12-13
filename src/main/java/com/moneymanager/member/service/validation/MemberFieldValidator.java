package com.moneymanager.member.service.validation;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.exception.ApplicationException;
import org.springframework.stereotype.Component;

import static com.moneymanager.global.enums.ErrorCode.*;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.service.validation<br>
 * 파일이름       : MemberFieldValidator<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-09-04<br>
 * 역할             : 회원 필드값의 유효성 검증
 * </p>
 */
@Component
public class MemberFieldValidator {

    private static final String USERNAME_ALLOWED_CHARS_REGEX = "^[a-zA-Z0-9]*$";
    private static final String USERNAME_STARTS_WITH_LETTER_REGEX = "^[a-zA-Z].*$";
    private static final String PASSWORD_ALLOWED_CHARS_REGEX = "^(?:(?=.*[A-Za-z])(?=.*[0-9])|(?=.*[A-Za-z])(?=.*[!#%^*]))[A-Za-z0-9!#%^*]+$";
    private static final String BIRTH_REGEX = "^\\d{4}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])$";
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9][a-zA-Z0-9_%+-]*(?:\\.[a-zA-Z0-9_%+-]+)*" + "@" + "[a-zA-Z0-9]+(?:[a-zA-Z0-9-]*[a-zA-Z0-9])?" + "(\\.[A-Za-z]{2,})+$";

    @WorkStep("아이디 유효성 검사")
    public void validateUsername(String username) {
        //필수값
        if(username == null || username.trim().isBlank()) {
            throw new ApplicationException(REQUIRED_VALUE, "error.member.username.required");
        }

        //길이 검증
        if(username.length() < 4 || username.length() > 15 ) {
            throw new ApplicationException(INVALID_LENGTH, "error.member.username.length");
        }

        //형식 검증
        if (!username.matches(USERNAME_ALLOWED_CHARS_REGEX)) {
            throw new ApplicationException(INVALID_FORMAT, "error.member.username.invalidFormat");
        }else if (!username.matches(USERNAME_STARTS_WITH_LETTER_REGEX)) {
            throw new ApplicationException(INVALID_FORMAT, "error.member.username.invalidStart");
        }
    }

    @WorkStep("비밀번호 유효성 검사")
    public void validatePassword(String value) {
        //필수값
        if(value == null || value.trim().isBlank()) {
            throw new ApplicationException(REQUIRED_VALUE, "error.member.password.required");
        }

        //길이 검증
        if(value.length() < 8 || value.length() > 20) {
            throw new ApplicationException(INVALID_LENGTH, "error.member.password.length");
        }

        //형식 검증
        if(!value.matches(PASSWORD_ALLOWED_CHARS_REGEX)) {
            throw new ApplicationException(INVALID_FORMAT, "error.member.password.format");
        }
    }

    @WorkStep("이름 유효성 검사")
    public void validateName(String value) {
        //필수값
        if(value == null || value.trim().isBlank()) {
            throw new ApplicationException(REQUIRED_VALUE, "error.member.name.required");
        }

        //길이 검증
        if(value.length() < 2 || value.length() > 5) {
            throw new ApplicationException(INVALID_LENGTH, "error.member.name.length");
        }

        //형식 검증
        if(!value.matches("^[가-힣]+$")) {
            throw new ApplicationException(INVALID_FORMAT, "error.member.name.format");
        }
    }

    @WorkStep("생년월일 유효성 검사")
    public void validateBirthDate(String value) {
        //길이 검증
        if(value.length() != 8) {
            throw new ApplicationException(INVALID_LENGTH, "error.member.birthdate.format");
        }

        //형식 검증
        if(!value.matches(BIRTH_REGEX)) {
            throw new ApplicationException(INVALID_FORMAT, "error.member.birthdate.format");
        }
    }

    @WorkStep("이메일 유효성 검사")
    public void validateEmail(String email) {
        //필수값
        if(email == null || email.trim().isBlank()) {
            throw new ApplicationException(REQUIRED_VALUE, "error.member.email.required");
        }

        //형식
        if(!email.matches(EMAIL_REGEX)) {
            throw new ApplicationException(INVALID_FORMAT, "error.member.email.format");
        }
    }

}