package com.moneymanager.global.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.BOOLEAN;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Named.named;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.validation<br>
 * 파일이름       : EmailValidatorTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : EmailValidator 단위 테스트
 * </p>
 */
@DisplayName("이메일 형식 검증 테스트")
class EmailValidatorTest {

	@ParameterizedTest
	@ValueSource(strings = {
			"a@test.com",
			"abc@test.com",
			"apple123@google.com"
	})
	@DisplayName("정상적인 이메일이면 true를 반환한다.")
	void returnsTrue_whenEmailIsValid(String email) {
		//when
		boolean result = EmailValidator.isValid(email);
		
		//then
		assertThat(result).isTrue();
	}

	@ParameterizedTest
	@NullAndEmptySource
	@MethodSource("invalidEmails")
	@DisplayName("유효하지 않은 이메일이면 false을 반환한다.")
	void returnsFalse_whenEmailIsInvalid(String email) {
		//when
		boolean result = EmailValidator.isValid(email);

		//then
		assertThat(result).isFalse();
	}

	static Stream<Arguments> invalidEmails() {
		return Stream.of(
				Arguments.of(
						named("@가 없는 이메일", "appletest.com")
				),
				Arguments.of(
						named("@가 맨 뒤에 있는 이메일", "apple@")
				),
				Arguments.of(
						named("@가 두 개 이상인 이메일", "apple@test@com")
				)
		);
	}

}