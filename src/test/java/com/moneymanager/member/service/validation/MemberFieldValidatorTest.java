package com.moneymanager.member.service.validation;

import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.stream.StringTestStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.security.core.parameters.P;

import java.util.stream.Stream;

import static com.moneymanager.global.enums.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Named.named;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.service.validation<br>
 * 파일이름       : MemberFieldValidatorTest<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-09-23<br>
 * 역할             : MemberFieldValidator 단위 테스트
 * </p>
 */
@DisplayName("MemberFieldValidator 테스트")
class MemberFieldValidatorTest {

    MemberFieldValidator target = new MemberFieldValidator();

    @Nested
    @DisplayName("아이디 검증 메서드는")
    class Username {

        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("validFormat")
        @DisplayName("정상적인 형식이면 검증에 통과한다.")
        void validates_whenFormatIsValid(String username) {
            //when
            assertThatCode(() -> target.validateUsername(username))
                    .doesNotThrowAnyException();
        }

        static Stream<Arguments> validFormat() {
            return Stream.of(
                    Arguments.of(
                            named("대문자만 포함된 아이디", "ABCED")
                    ),
                    Arguments.of(
                            named("소문자만 포함된 아이디", "abcde")
                    ),
                    Arguments.of(
                            named("영어 + 숫자 조합인 아이디", "aBc123")
                    )
            );
        }

        @ParameterizedTest(name = "[{index}] {0} 아이디")
        @MethodSource("validLength")
        @DisplayName("정상적인 길이면 검증에 통과한다.")
        void validates_whenLengthIsValid(String username) {
            //when
            assertThatCode(() -> target.validateUsername(username))
                    .doesNotThrowAnyException();
        }

        static Stream<Arguments> validLength() {
            return StringTestStream.validLengths("a", 4, 15);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("com.moneymanager.support.stream.StringTestStream#blankStrings")
        @DisplayName("null이거나 비어있으면 예외가 발생한다.")
        void throwsException_whenUsernameIsNullOrEmpty(String username) {
            //when
            Throwable throwable = catchThrowable(() -> target.validateUsername(username));

            //then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(REQUIRED_VALUE)
                    .hasMessageKey("error.member.username.required");
        }

        @ParameterizedTest
        @MethodSource("invalidLength")
        @DisplayName("길이가 범위에서 벗어나면 예외가 발생한다.")
        void throwsException_whenLengthIsInvalid(String username) {
            //when
            Throwable throwable = catchThrowable(() -> target.validateUsername(username));

            //then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(INVALID_LENGTH)
                    .hasMessageKey("error.member.username.length");
        }

        static Stream<Arguments> invalidLength() {
            return StringTestStream.invalidLengths("a", 4, 15);
        }

        @ParameterizedTest
        @MethodSource("invalidFormat")
        @DisplayName("유효하지 않은 형식이면 예외가 발생한다.")
        void throwsException_whenFormatIsInvalid(String username) {
            //when
            Throwable throwable = catchThrowable(() -> target.validateUsername(username));

            //then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(INVALID_FORMAT)
                    .hasMessageKey("error.member.username.invalidFormat");
        }

        static Stream<Arguments> invalidFormat() {
            return Stream.of(
                    Arguments.of(
                            named("특수문자가 포함된 아이디", "abc!!")
                    ),
                    Arguments.of(
                            named("한글이 포함된 아이디", "아이디12")
                    )
            );
        }

        @ParameterizedTest
        @ValueSource(strings = {"12345", "123abc"})
        @DisplayName("숫자로 시작하는 아이디면 예외가 발생한다.")
        void throwsException_whenStartsWithNumber(String username) {
            //when
            Throwable throwable = catchThrowable(() -> target.validateUsername(username));

            //then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(INVALID_FORMAT)
                    .hasMessageKey("error.member.username.invalidStart");
        }

    }


    @Nested
    @DisplayName("이메일 검증 메서드는")
    class Email {

        @ParameterizedTest
        @MethodSource("validEmail")
        @DisplayName("정상적인 이메일이면 검증에 통과한다.")
        void validate_whenEmailIsValid(String email) {
        	//when
            assertThatCode(() -> target.validateEmail(email))
                    .doesNotThrowAnyException();
        }

        static Stream<Arguments> validEmail() {
            return Stream.of(
                    Arguments.of(
                        named("@ 기호가 1개인 이메일", "teSt@naver.com")
                    ),
                    Arguments.of(
                            named("로컬파트에 특수문자 기호가 모두 1개씩 있는 이메일", "t.e_s%t+in-g@naver.com")
                    ),
                    Arguments.of(
                            named("로컬파트에 마침표를 제외한 동일한 특수문자가 연속으로 있는 이메일", "te%%st@naver.com")
                    ),
                    Arguments.of(
                            named("도메인파트에 하이픈이 1개 있는 이메일", "test123@na-ver.com")
                    ),
                    Arguments.of(
                            named("도메인파트에 하이픈이 연속으로 있는 이메일", "test123@na--ver.com")
                    ),
                    Arguments.of(
                            named("도메인파트에 하이픈이 여러개 있는 이메일", "test123@na-ve-r.com")
                    ),
                    Arguments.of(
                            named("최상위 도메인이 2글자인 이메일", "test123@naver.co")
                    ),
                    Arguments.of(
                            named("최상위 도메인이 5글자 이상인 이메일", "test123@naver.comcom")
                    )
            );
        }

        @ParameterizedTest
        @NullAndEmptySource
        @MethodSource("com.moneymanager.support.stream.StringTestStream#blankStrings")
        @DisplayName("null이거나 비어있으면 예외가 발생한다.")
        void throwsException_whenRequestIsNullOrBlank(String email) {
        	//when
            Throwable throwable = catchThrowable(() -> target.validateEmail(email));

        	//then
        	ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(REQUIRED_VALUE)
                    .hasMessageKey("error.member.email.required");
        }

        @ParameterizedTest
        @MethodSource("invalidLocalEmail")
        @DisplayName("이메일 로컬파트가 유효하지 않으면 예외가 발생한다.")
        void throwsException_whenLocalIsInvalid(String email) {
        	//when
            Throwable throwable = catchThrowable(() -> target.validateEmail(email));
        	
        	//then
        	ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(INVALID_FORMAT)
                    .hasMessageKey("error.member.email.format");
        }

        static Stream<Arguments> invalidLocalEmail() {
            return Stream.of(
                    Arguments.of(
                            named("한글이 포함된 이메일", "apple한@test.com")
                    ),
                    Arguments.of(
                            named("한자가 포함된 이메일", "apple瀚@test.com")
                    ),
                    Arguments.of(
                            named("허용하지 않은 특수문자가 포함된 이메일", "ap!!!ple@test.com")
                    ),
                    Arguments.of(
                            named("맨 앞이 마침표인 이메일", ".apple@test.com")
                    ),
                    Arguments.of(
                            named("맨 뒤가 마침표인 이메일", "apple.@test.com")
                    ),
                    Arguments.of(
                            named("마침표가 연속인 이메일", "app..le@test.com")
                    ),
                    Arguments.of(
                            named("@ 기호가 2개인 이메일", "app@le@test.com")
                    )
            );
        }

        @ParameterizedTest
        @MethodSource("invalidDomain")
        @DisplayName("이메일 도메인파트가 유효하지 않으면 예외가 발생한다.")
        void throwsException_whenDomainIsInvalid(String email) {
            //when
            Throwable throwable = catchThrowable(() -> target.validateEmail(email));

        	//then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(INVALID_FORMAT)
                    .hasMessageKey("error.member.email.format");
        }

        static Stream<Arguments> invalidDomain() {
            return Stream.of(
                    Arguments.of(
                            named("한글이 포함된 이메일", "test123@t이est.com")
                    ),
                    Arguments.of(
                            named("한자가 포함된 이메일", "test123@te瀚st.com")
                    ),
                    Arguments.of(
                            named("허용하지 않은 특수문자가 포함된 이메일", "test123@te+st.com")
                    ),
                    Arguments.of(
                            named("마침표가 없는 이메일", "test123@testcom")
                    ),
                    Arguments.of(
                            named("맨 앞이 하이픈으로 시작하는 이메일", "test123@-test.com")
                    ),
                    Arguments.of(
                            named("맨 끝이 하이픈으로 끝나는 이메일", "test123@test-.com")
                    )
            );
        }
        
        @ParameterizedTest
        @MethodSource("invalidTopDomain")
        @DisplayName("최상위 도메인에서 유효하지 않으면 예외가 발생한다.")
        void throwsException_whenTopDomainIsInvalid(String email) {
            //when
            Throwable throwable = catchThrowable(() -> target.validateEmail(email));

            //then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(INVALID_FORMAT)
                    .hasMessageKey("error.member.email.format");
        }

        static Stream<Arguments> invalidTopDomain() {
            return Stream.of(
                    Arguments.of(
                            named("한글이 포함된 이메일", "hong123@test.co한m")
                    ),
                    Arguments.of(
                            named("숫자가 포함된 이메일", "hong123@test.co1m")
                    ),
                    Arguments.of(
                            named("특수문자가 포함된 이메일", "hong123@test.co.m")
                    ),
                    Arguments.of(
                            named("길이가 1인 이메일", "hong123@test.c")
                    ),
                    Arguments.of(
                            named("길이가 0인 이메일", "hong123@test.")
                    )
            );
        }
    }

}