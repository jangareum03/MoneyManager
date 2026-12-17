package com.moneymanager.member.service.email.validation;

import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static com.moneymanager.global.enums.ErrorCode.*;
import static com.moneymanager.support.stream.StringTestStream.invalidLengths;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Named.named;
import static org.mockito.BDDMockito.given;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.email.validation<br>
 * 파일이름       : EmailAuthValidatorTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : EmailAuthValidator 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailAuthValidator 테스트")
class EmailAuthValidatorTest {

	@Mock
	private EmailVerificationRedisService redisService;

	@InjectMocks
	private EmailAuthValidator target;

	@Nested
	@DisplayName("인증번호 검증")
	class ValidateEmailCode {

		String email = MemberTestData.DEFAULT_EMAIL;

		@ParameterizedTest
		@NullAndEmptySource
		@MethodSource("com.moneymanager.support.stream.StringTestStream#blankStrings")
		@DisplayName("인증번호가 null이거나 비어있으면 예외가 발생한다.")
		void throwsException_whenCodeIsNullOrBlank(String code) {
			//when
			Throwable throwable = catchThrowable(() -> target.validateEmailCode(email, code));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(REQUIRED_VALUE)
					.hasMessageKey("error.member.emailCode.required");
		}
		
		@ParameterizedTest(name ="[{index}] {0} 인증코드")
		@MethodSource("invalidCodes")
		@DisplayName("인증번호 형식이 유효하지 않으면 예외가 발생한다.")
		void throwsException_whenCodeIsInvalid(String code) {
			//when
			Throwable throwable = catchThrowable(() -> target.validateEmailCode(email, code));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(INVALID_FORMAT)
					.hasMessageKey("error.member.emailCode.invalid");
		}

		static Stream<Arguments> invalidCodes() {
			return Stream.concat(
					Stream.of(
							Arguments.of(
									named("한글이 포함된", "한12345")
							),
							Arguments.of(
									named("영어가 포함된", "1a2B45")
							)
					),
					invalidLengths("1", 6, 6)
			);
		}

		@Test
		@DisplayName("저장된 인증번호가 없으면 예외가 발생한다.")
		void throwsException_whenCodeDoesNotExist() {
			//given
			String code = "123456";

			given(redisService.getVerificationCode(email))
					.willReturn(null);

			//when
			Throwable throwable = catchThrowable(() -> target.validateEmailCode(email, code));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(DATA_EXPIRED)
					.hasMessageKey("error.member.email.expired");
		}

		@Test
		@DisplayName("저장된 인증번호와 일치하지 않으면 예외가 발생한다.")
		void throwsException_whenCodeIsMismatch() {
			//given
			String email = MemberTestData.DEFAULT_EMAIL;

			String inputCode= "654321";
			String savedCode = "123456";

			given(redisService.getVerificationCode(email))
					.willReturn(savedCode);

			//when
			Throwable throwable = catchThrowable(() -> target.validateEmailCode(email, inputCode));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(MISMATCH)
					.hasMessageKey("error.member.emailCode.mismatch");
		}

	}

}