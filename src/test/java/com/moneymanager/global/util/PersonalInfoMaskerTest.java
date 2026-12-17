package com.moneymanager.global.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.util<br>
 * 파일이름       : PersonalInfoMaskerTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : PersonalInfoMasker 단위 테스트
 * </p>
 */
@DisplayName("개인정보 마스킹 테스트")
class PersonalInfoMaskerTest {

	@Test
	@DisplayName("유효하지 않은 이메일이면 예외가 발생한다.")
	void throwsException_whenEmailIsInvalid() {
		//when
		assertThatCode(() -> PersonalInfoMasker.maskEmail(null))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"a@test.com",
			"ab@test.com",
			"abc@test.com",
			"abcd@test.com",
			"abcde@test.com"
	})
	@DisplayName("로컬 파트 길이가 5이하면 맨 앞에만 마스킹 처리에서 제외된다.")
	void masksEmail_whenLocalLengthIsFiveBelow(String email) {
		//when
		String result = PersonalInfoMasker.maskEmail(email);
		
		//then
		assertThat(result).isEqualTo("a***@test.com");
	}

	@ParameterizedTest
	@MethodSource("validEmail")
	@DisplayName("로컬 파트 길이가 6이상 이면 맨 앞에서 3글자를 마스킹 처리에서 제외된다.")
	void masksEmail_whenLocalLengthThanSix(String email, String expected) {
		//when
		String result = PersonalInfoMasker.maskEmail(email);

		//then
		assertThat(result).isEqualTo(expected);
	}

	static Stream<Arguments> validEmail() {
		return Stream.of(
				Arguments.of("abcde1@example.com", "abc***@example.com"),
				Arguments.of("hong123@naver.com", "hon***@naver.com"),
				Arguments.of("honghong123!!@google.com", "hon***@google.com")
		);
	}
	
}