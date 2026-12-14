package com.moneymanager.member.service.validation;

import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.stream.StringTestStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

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
    @DisplayName("비밀번호 검증 메서드에서")
    class Password {

        @ParameterizedTest
        @MethodSource("validPasswords")
        @DisplayName("올바른 비밀번호는 검증을 통과한다.")
        void validates_whenPasswordIsValid(String password) {
        	//when
            assertThatCode(() -> target.validatePassword(password))
                    .doesNotThrowAnyException();
        }

        static Stream<Arguments> validPasswords() {
            return Stream.of(
               Arguments.of(
                       named("영어와 숫자 조합으로 8글자(최소)", "applE123")
               ),
                Arguments.of(
                        named("영어와 특수문자 조합으로 8글자(최소)", "Pass!%##")
                ),
                Arguments.of(
                        named("영어, 숫자, 특수문자 조합으로 20글자(최대)", "Pass1234^*".repeat(2))
                )
            );
        }
        
        @Nested
        @DisplayName("필수값 검증은")
        class Required {

            @ParameterizedTest
            @NullAndEmptySource
            @MethodSource("com.moneymanager.support.stream.StringTestStream#blankStrings")
            @DisplayName("null이거나 비어있으면 예외가 발생한다.")
            void throwsException_whenPasswordIsNullOrBlank(String password) {
                //when
                Throwable throwable = catchThrowable(() -> target.validatePassword(password));

                //then
                ApplicationExceptionAssert.assertThatApplicationException(throwable)
                        .hasErrorCode(REQUIRED_VALUE)
                        .hasMessageKey("error.member.password.required");
            }
            
        }
        
        @Nested
        @DisplayName("길이 검증은")
        class Length {
            
            @ParameterizedTest
			@MethodSource("invalidMinLength")
            @DisplayName("최소 길이 미만이면 예외가 발생한다.")
            void throwsException_whenPasswordBelowMinLength(String password) {
            	//when
				Throwable throwable = catchThrowable(() -> target.validatePassword(password));
            	
            	//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_LENGTH)
						.hasMessageKey("error.member.password.length");
            }

			static Stream<Arguments> invalidMinLength() {
				return Stream.of(
						Arguments.of(
								named("6길이 비밀번호", "Pass12")
						),
						Arguments.of(
								named("7길이 비밀번호", "Pass12!")
						)
				);
			}

            @ParameterizedTest
			@MethodSource("invalidMaxLength")
            @DisplayName("최대 길이를 초과하면 예외가 발생한다.")
            void throwsException_whenPasswordExceedsMaxLength(String password) {
                //when
				Throwable throwable = catchThrowable(() -> target.validatePassword(password));

                //then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_LENGTH)
						.hasMessageKey("error.member.password.length");
            }

			static Stream<Arguments> invalidMaxLength() {
				return Stream.of(
						Arguments.of(
								named("21길이 비밀번호", "Pass12!".repeat(3))
						),
						Arguments.of(
								named("22길이 비밀번호", "Pass12!")
						)
				);
			}
            
        }
        
        @Nested
        @DisplayName("형식 검증은")
        class Format {
            
            @ParameterizedTest
			@MethodSource
            @DisplayName("영문자만 있으면 예외가 발생한다.")
            void throwsException_whenPasswordContainsOnlyLetters(String password) {
            	//when
				Throwable throwable = catchThrowable(() -> target.validatePassword(password));
            	
            	//then
            	ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.password.format");
            }

			static Stream<Arguments> throwsException_whenPasswordContainsOnlyLetters() {
				return Stream.of(
						Arguments.of(
								named("8길이 비밀번호", "a".repeat(8))
						),
						Arguments.of(
								named("20길이 비밀번호", "Pass".repeat(5))
						)
				);
			}
            
            @ParameterizedTest
			@MethodSource
            @DisplayName("숫자만 있으면 예외가 발생한다.")
            void throwsException_whenPasswordContainsOnlyNumbers(String password) {
				//when
				Throwable throwable = catchThrowable(() -> target.validatePassword(password));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.password.format");
            }

			static Stream<Arguments> throwsException_whenPasswordContainsOnlyNumbers() {
				return Stream.of(
						Arguments.of(
								named("8길이 비밀번호", "1".repeat(8))
						),
						Arguments.of(
								named("20길이 비밀번호", "12345".repeat(4))
						)
				);
			}

            @ParameterizedTest
			@MethodSource
            @DisplayName("허용하는 문자 외 다른 문자가 포함되면 예외가 발생한다.")
            void throwsException_whenPasswordContainsDisallowedCharacters(String password) {
				//when
				Throwable throwable = catchThrowable(() -> target.validatePassword(password));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.password.format");
            }

			static Stream<Arguments> throwsException_whenPasswordContainsDisallowedCharacters() {
				return Stream.of(
						Arguments.of(
								named("한글이 포함된 비밀번호", "Pass12!!" + "가")
						),
						Arguments.of(
								named("한자가 포함된 비밀번호", "Pass12##" + "家")
						)
				);
			}

			@ParameterizedTest
			@MethodSource
            @DisplayName("허용된 특수문자 말고 다른 문자가 포함되면 예외가 발생한다.")
            void throwsException_whenPasswordContainsDisallowedSpecialCharacters(String password) {
				//when
				Throwable throwable = catchThrowable(() -> target.validatePassword(password));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.password.format");
            }

			static Stream<Arguments> throwsException_whenPasswordContainsDisallowedSpecialCharacters() {
				return Stream.of(
						Arguments.of(
								named("기본 특수문자가 포함된 비밀번호", "Pass12!!" + "&")
						),
						Arguments.of(
								named("이모지가 포함된 비밀번호", "Pass12##" + "😋")
						)
				);
			}

        }

    }


	@Nested
	@DisplayName("이름 검증 메서드에서")
	class Name {

		@ParameterizedTest
		@MethodSource
		@DisplayName("올바른 이름은 검증을 통과한다.")
		void validates_whenValueIsValid(String value) {
			//when
			assertThatCode(() -> target.validateName(value))
					.doesNotThrowAnyException();
		}

		static Stream<Arguments> validates_whenValueIsValid() {
			return Stream.of(
					Arguments.of(
							named("한글 2글자(최소)", "길동")
					),
					Arguments.of(
							named("한글 3글자", "홍길동")
					),
					Arguments.of(
							named("한글 5글자(최대)", "이름입니다")
					)
			);
		}

		@Nested
		@DisplayName("필수값 검증은")
		class Required {

			@ParameterizedTest
			@NullAndEmptySource
			@MethodSource("com.moneymanager.support.stream.StringTestStream#blankStrings")
			@DisplayName("null이거나 비어있으면 예외가 발생한다.")
			void throwsException_whenValueIsNullOrBlank(String password) {
				//when
				Throwable throwable = catchThrowable(() -> target.validateName(password));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(REQUIRED_VALUE)
						.hasMessageKey("error.member.name.required");
			}

		}

		@Nested
		@DisplayName("길이 검증은")
		class Length {

			@Test
			@DisplayName("최소 길이 미만이면 예외가 발생한다.")
			void throwsException_whenNameBelowMinLength() {
				//when
				Throwable throwable = catchThrowable(() -> target.validateName("김"));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_LENGTH)
						.hasMessageKey("error.member.name.length");
			}

			@ParameterizedTest
			@MethodSource
			@DisplayName("최대 길이를 초과하면 예외가 발생한다.")
			void throwsException_whenValueExceedsMaxLength(String value) {
				//when
				Throwable throwable = catchThrowable(() -> target.validateName(value));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_LENGTH)
						.hasMessageKey("error.member.name.length");
			}

			static Stream<Arguments> throwsException_whenValueExceedsMaxLength() {
				return Stream.of(
						Arguments.of(
								named("6길이 이름", "홍길동".repeat(2))
						),
						Arguments.of(
								named("7길이 이름", "가나다라마바사")
						)
				);
			}

		}

		@Nested
		@DisplayName("형식 검증은")
		class Format {

			@ParameterizedTest
			@MethodSource
			@DisplayName("허용하는 문자 외 다른 문자가 포함되면 예외가 발생한다.")
			void throwsException_whenValueContainsDisallowedCharacters(String value) {
				//when
				Throwable throwable = catchThrowable(() -> target.validateName(value));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.name.format");
			}

			static Stream<Arguments> throwsException_whenValueContainsDisallowedCharacters() {
				return Stream.of(
						Arguments.of(
								named("영어가 포함된 이름", "한글a")
						),
						Arguments.of(
								named("한자가 포함된 이름", "金철수")
						),
						Arguments.of(
								named("숫자가 포함된 이름", "1철수")
						),
						Arguments.of(
								named("특수문자가 포함된 이름", "#철수")
						)
				);
			}

		}

	}


	@Nested
	@DisplayName("생년월일 검증 메서드는")
	class Birthdate {

		@ParameterizedTest
		@MethodSource
		@DisplayName("올바른 날짜는 검증을 통과한다.")
		void validates_whenValueIsValid(String value) {
			//when
			assertThatCode(() -> target.validateBirthDate(value))
					.doesNotThrowAnyException();
		}

		static Stream<Arguments> validates_whenValueIsValid() {
			return Stream.of(
					Arguments.of(
							named("1800년대 연초", "18000101")
					),
					Arguments.of(
							named("1900년대 6월 15일", "19200615")
					),
					Arguments.of(
							named("2000년대 10월 22일 ", "20151022")
					),
					Arguments.of(
							named("3000년대 연말", "39991231")
					)
			);
		}

		@Nested
		@DisplayName("길이 검증은")
		class Length {

			@ParameterizedTest
			@MethodSource
			@DisplayName("허용된 길이가 아니면 예외가 발생한다.")
			void throwsException_whenValueOutOfLength(String value) {
				//when
				Throwable throwable = catchThrowable(() -> target.validateBirthDate(value));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_LENGTH)
						.hasMessageKey("error.member.birthdate.format");
			}

			static Stream<Arguments> throwsException_whenValueOutOfLength() {
				return Stream.of(
						Arguments.of(
								named("7글자 날짜", "1990111")
						),
						Arguments.of(
								named("9글자 날짜", "123401011")
						)
				);
			}

		}

		@Nested
		@DisplayName("형식 검증은")
		class Format {

			@ParameterizedTest
			@MethodSource
			@DisplayName("월이 잘못된 값이면 예외가 발생한다.")
			void throwsException_whenMonthIsInvalid(String value) {
				//when
				Throwable throwable = catchThrowable(() -> target.validateBirthDate(value));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.birthdate.format");
			}

			static Stream<Arguments> throwsException_whenMonthIsInvalid() {
				return Stream.of(
						Arguments.of(
								named("월이 0월인 날짜", "19950001")
						),
						Arguments.of(
								named("월이 13월인 날짜", "19951301")
						)
				);
			}

			@ParameterizedTest
			@MethodSource
			@DisplayName("일이 잘못된 값이면 예외가 발생한다.")
			void throwsException_whenDayIsInvalid(String value) {
				//when
				Throwable throwable = catchThrowable(() -> target.validateBirthDate(value));

				//then
				ApplicationExceptionAssert.assertThatApplicationException(throwable)
						.hasErrorCode(INVALID_FORMAT)
						.hasMessageKey("error.member.birthdate.format");
			}

			static Stream<Arguments> throwsException_whenDayIsInvalid() {
				return Stream.of(
						Arguments.of(
								named("일이 0일인 날짜", "19950100")
						),
						Arguments.of(
								named("일이 32일인 날짜", "19951332")
						)
				);
			}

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