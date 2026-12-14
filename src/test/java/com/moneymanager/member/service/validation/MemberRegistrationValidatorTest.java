package com.moneymanager.member.service.validation;

import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import com.moneymanager.member.enums.Gender;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.moneymanager.global.enums.ErrorCode.INVALID_FORMAT;
import static com.moneymanager.global.enums.ErrorCode.REQUIRED_VALUE;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.*;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.validation<br>
 * 파일이름       : MemberRegistrationValidatorTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-14<br>
 * 역할              : MemberRegistrationValidator 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MemberFieldValidator 단위 테스트")
class MemberRegistrationValidatorTest {

	@Mock
	private MemberFieldValidator fieldValidator;

	@Mock
	private MemberDuplicateValidator duplicateValidator;

	@InjectMocks
	private MemberRegistrationValidator target;

	@Nested
	@DisplayName("아이디 입력값 검증 메서드에서")
	class Username {

		@Test
		@DisplayName("올바르지 않은 아이디는 예외를 발생시킨다.")
		void throwsException_whenUsernameIsInvalid() {
			//given
			String username = "";
			MemberCreateRequest request = new MemberCreateRequest(
					username,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19951010",
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);

			willThrow(
					new ApplicationException(REQUIRED_VALUE, "error.member.username.required")
			)
					.given(fieldValidator)
					.validateUsername(username);

			//when
			Throwable throwable = catchThrowable(() -> target.validateSignup(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(REQUIRED_VALUE)
					.hasMessageKey("error.signup.validation")
					.hasFieldErrorCount(1)
					.hasFieldError("username", "error.member.username.required");

			verify(duplicateValidator, never()).existsUsername(username);
		}

		@Test
		@DisplayName("중복된 아이디는 예외를 발생키니다.")
		void throwsException_whenUsernameIsDuplication() {
			//given
			given(duplicateValidator.existsUsername(MemberData.USERNAME))
					.willReturn(true);

			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.USERNAME,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19951010",
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);

			//when
			Throwable throwable = catchThrowable(() -> target.validateSignup(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(REQUIRED_VALUE)
					.hasMessageKey("error.signup.validation")
					.hasFieldErrorCount(1)
					.hasFieldError("username", "error.member.username.duplicate");

			verify(fieldValidator).validateUsername(MemberData.USERNAME);
		}

	}

	@Nested
	@DisplayName("이메일 입력값 검증 메서드에서")
	class Email {

		@Test
		@DisplayName("올바르지 않은 이메일은 예외를 발생시킨다.")
		void throwsException_whenEmailIsInvalid() {
			//given
			String email = "em";
			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.EMAIL,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19951010",
					email,
					Gender.NORMAL.getValue()
			);

			willThrow(
					new ApplicationException(INVALID_FORMAT, "error.member.email.format")
			)
					.given(fieldValidator)
					.validateEmail(email);

			//when
			Throwable throwable = catchThrowable(() -> target.validateSignup(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(REQUIRED_VALUE)
					.hasMessageKey("error.signup.validation")
					.hasFieldErrorCount(1)
					.hasFieldError("email", "error.member.email.format");

			verify(duplicateValidator, never()).existsEmail(email);
		}

		@Test
		@DisplayName("중복된 이메일은 예외를 발생키니다.")
		void throwsException_whenEmailIsDuplication() {
			//given
			given(duplicateValidator.existsEmail(MemberData.EMAIL))
					.willReturn(true);

			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.USERNAME,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19951010",
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);

			//when
			Throwable throwable = catchThrowable(() -> target.validateSignup(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(REQUIRED_VALUE)
					.hasMessageKey("error.signup.validation")
					.hasFieldErrorCount(1)
					.hasFieldError("email", "error.member.email.duplicate");

			verify(fieldValidator).validateEmail(MemberData.EMAIL);
		}

	}

	@Nested
	@DisplayName("생년월일 입력값 검증 메서드에서")
	class Birthdate {
		
		@Test
		@DisplayName("생년월일이 null이면 검증을 하지 않는다.")
		void doesNothing_whenBirthIsNull() {
			//given
			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.EMAIL,
					MemberData.PASSWORD,
					MemberData.NAME,
					null,
					MemberData.EMAIL,
					Gender.NORMAL.getValue()
			);
			
			//when
			target.validateSignup(request);
			
			//then
			verify(fieldValidator, never()).validateBirthDate(anyString());
		}
		
	}
	
	@Nested
	@DisplayName("입력값 검증 메서드에서")
	class Signup {
		
		@Test
		@DisplayName("검증 기능을 순서대로 호출한다.")
		void validates_whenOrdersCall() {
			//given
			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.USERNAME,
					MemberData.PASSWORD,
					MemberData.NAME,
					"19940101",
					MemberData.EMAIL,
					Gender.MALE.getValue()
			);
			
			//when
			assertThatCode(() -> target.validateSignup(request))
					.doesNotThrowAnyException();
			
			//then
			InOrder order = inOrder(fieldValidator, duplicateValidator);

			order.verify(fieldValidator).validateUsername(anyString());
			order.verify(fieldValidator).validatePassword(anyString());
			order.verify(fieldValidator).validateName(anyString());
			order.verify(fieldValidator).validateEmail(anyString());
			order.verify(fieldValidator).validateBirthDate(anyString());
		}
		
		@Test
		@DisplayName("잘못된 필드들에 대한 오류메시지가 예외에 추가된다.")
		void throwsException_whenFieldErrorContainsMessage() {
			//given
			willThrow(
					new ApplicationException(ErrorCode.DUPLICATE_DATA, "error.member.username.duplicate")
			).given(duplicateValidator)
					.existsUsername(MemberData.USERNAME);

			willThrow(
				new ApplicationException(REQUIRED_VALUE, "error.member.name.required")
			).given(fieldValidator)
					.validateName("");

			MemberCreateRequest request = new MemberCreateRequest(
					MemberData.USERNAME,
					MemberData.PASSWORD,
					"",
					"19940101",
					MemberData.EMAIL,
					Gender.MALE.getValue()
			);

			//when
			Throwable throwable = catchThrowable(() -> target.validateSignup(request));

			//then
			ApplicationExceptionAssert.assertThatApplicationException(throwable)
					.hasErrorCode(REQUIRED_VALUE)
					.hasMessageKey("error.signup.validation")
					.hasFieldErrorCount(2)
					.hasFieldError("username", "error.member.username.duplicate")
					.hasFieldError("name", "error.member.name.required");
		}
		
	}
	
}