package com.moneymanager.member.service.application;

import com.moneymanager.global.dto.FieldError;
import com.moneymanager.global.enums.ErrorCode;
import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import com.moneymanager.member.domain.dto.response.EmailAvailabilityResponse;
import com.moneymanager.member.domain.dto.response.UsernameAvailabilityResponse;
import com.moneymanager.member.entity.Member;
import com.moneymanager.member.entity.MemberDetail;
import com.moneymanager.member.enums.Gender;
import com.moneymanager.member.repository.MemberDetailRepository;
import com.moneymanager.member.repository.MemberRepository;
import com.moneymanager.member.service.email.redis.EmailVerificationRedisService;
import com.moneymanager.member.service.validation.MemberDuplicateValidator;
import com.moneymanager.member.service.validation.MemberFieldValidator;
import com.moneymanager.member.service.validation.MemberRegistrationValidator;
import com.moneymanager.support.ApplicationExceptionAssert;
import com.moneymanager.support.data.MemberData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static com.moneymanager.global.enums.ErrorCode.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.service.application<br>
 * 파일이름       : MemberInfoServiceTest<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-10-30<br>
 * 역할             : MemberInfoService 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MemberInfoService 단위 테스트")
class MemberInfoServiceTest {
    
    @Mock
    private EmailVerificationRedisService emailVerificationRedisService;

    @Mock
    private MemberFieldValidator fieldValidator;

    @Mock
    private MemberDuplicateValidator duplicateValidator;

    @Mock
    private MemberRegistrationValidator registrationValidator;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberDetailRepository memberDetailRepository;

    @InjectMocks
    private MemberInfoService target;

    @Nested
    @DisplayName("아이디 사용 가능 확인 메서드는")
    class VerificationUsername {

        @Test
        @DisplayName("요청값이 유효하지 않으면 예외가 발생한다.")
        void throwsException_whenRequestIsInvalid() {
        	//given
            String username = "test";

            willThrow(ApplicationException.class)
                    .given(fieldValidator)
                    .validateUsername(username);
        	
        	//when
            assertThatThrownBy(() -> {
                target.processUsernameVerification(username);
            })
                    .isInstanceOf(ApplicationException.class);
        	
        	//then
        	verifyNoInteractions(duplicateValidator);
        }
        
        @Test
        @DisplayName("사용 가능한 아이디면 사용 가능을 반환한다.")
        void returnsResponse_whenUsernameIsValid() {
        	//given
            String username = MemberData.USERNAME;

            willDoNothing()
                    .given(fieldValidator)
                    .validateUsername(username);

            given(duplicateValidator.existsUsername(username))
                    .willReturn(false);

        	//when
            UsernameAvailabilityResponse result =
                    target.processUsernameVerification(username);
        	
        	//then
        	assertThat(result)
                    .isNotNull()
                    .hasFieldOrPropertyWithValue("available", true);
        }

        @Test
        @DisplayName("이미 존재하는 아이디면 사용 불가를 반환한다.")
        void returnsResponse_whenUsernameIsDuplicate() {
            //given
            String username = MemberData.USERNAME;

            willDoNothing()
                    .given(fieldValidator)
                    .validateUsername(username);

            given(duplicateValidator.existsUsername(username))
                    .willReturn(true);

            //when
            UsernameAvailabilityResponse result =
                    target.processUsernameVerification(username);

            //then
            assertThat(result)
                    .isNotNull()
                    .hasFieldOrPropertyWithValue("available", false);
        }

    }


    @Nested
    @DisplayName("이메일 사용 가능 확인 메서드는")
    class VerificationEmail {

        @Test
        @DisplayName("이메일이 유효하지 않으면 예외가 발생한다.")
        void throwsException_whenEmailIsValid() {
            //given
            String email = MemberData.EMAIL;

            willThrow(ApplicationException.class)
                    .given(fieldValidator)
                    .validateEmail(email);

            //when
            assertThatThrownBy(() -> {
                target.processEmailVerification(email);
            })
                    .isInstanceOf(ApplicationException.class);

            //then
            verifyNoInteractions(duplicateValidator);
        }

        @Test
        @DisplayName("사용 가능한 이메일이면 사용 가능을 반환한다.")
        void returnsResponse_whenEmailIsValid() {
            //given
            String email = MemberData.EMAIL;

            given(duplicateValidator.existsEmail(email))
                    .willReturn(false);

            //when
            EmailAvailabilityResponse result =
                    target.processEmailVerification(email);

            //then
            assertThat(result)
                    .isNotNull()
                    .hasFieldOrPropertyWithValue("available", true);
        }

        @Test
        @DisplayName("이미 존재하는 이메일이면 사용 불가를 반환한다.")
        void returnsResponse_whenEmailIsDuplicate() {
            //given
            String email = MemberData.EMAIL;

            given(duplicateValidator.existsEmail(email))
                    .willReturn(true);

            //when
            EmailAvailabilityResponse result =
                    target.processEmailVerification(email);

            //then
            assertThat(result)
                    .isNotNull()
                    .hasFieldOrPropertyWithValue("available", false);
        }

    }


    @Nested
    @DisplayName("회원가입 메서드는")
    class Register {

        @Test
        @DisplayName("회원가입 흐름 순서대로 기능를 호출한다.")
        void callsOrder_whenRequestIsValid() {
        	//given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    MemberData.NAME,
                    "19950101",
                    MemberData.EMAIL,
                    Gender.NORMAL.getValue()
            );

            given(emailVerificationRedisService.existsVerificationToken(request.email()))
                    .willReturn(true);

        	//when
            assertThatCode(() -> target.register(request))
                    .doesNotThrowAnyException();

        	//then
            InOrder order = inOrder(registrationValidator, passwordEncoder, memberRepository, memberDetailRepository, emailVerificationRedisService);

            order.verify(registrationValidator).validateSignup(request);
            order.verify(emailVerificationRedisService).existsVerificationToken(request.email());
            order.verify(passwordEncoder).encode(request.password());
            order.verify(memberRepository).insert(any(Member.class));
            order.verify(memberDetailRepository).insert(any(MemberDetail.class));
        }

        @Test
        @DisplayName("비밀번호는 암호화처리되어 저장된다.")
        void savesEncodePassword() {
        	//given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    MemberData.NAME,
                    "19950101",
                    MemberData.EMAIL,
                    Gender.NORMAL.getValue()
            );

            given(emailVerificationRedisService.existsVerificationToken(request.email()))
                    .willReturn(true);

            //when
            assertThatCode(() -> target.register(request))
                    .doesNotThrowAnyException();

        	//then
        	ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);

            verify(memberRepository).insert(captor.capture());

            Member savedMember = captor.getValue();

            assertThat(savedMember.getPassword()).isNotEqualTo(request.password());
        }

        @Test
        @DisplayName("요청이 문제라면 그 후 기능을 호출하지 않는다.")
        void doesNotProceed_whenRequestIsInvalid() {
        	//given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    MemberData.NAME,
                    "19950101",
                    MemberData.EMAIL,
                    Gender.NORMAL.getValue()
            );

            willThrow(
                    new ApplicationException(
                            ErrorCode.REQUIRED_VALUE,
                            "error.signup.validation",
                            List.of(
                                    new FieldError("username", "error.member.username.duplicate"),
                                    new FieldError("email", "error.member.email.required")
                            )
                    )
            )
                    .given(registrationValidator)
                            .validateSignup(request);

        	//when
            Throwable throwable = catchThrowable(() -> target.register(request));

        	//then
            ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(REQUIRED_VALUE)
                    .hasMessageKey("error.signup.validation")
                    .hasFieldErrorCount(2)
                    .hasFieldError("username")
                    .hasFieldError("email");

            verifyNoInteractions(emailVerificationRedisService);
            verifyNoInteractions(passwordEncoder);
            verifyNoInteractions(memberRepository);
            verifyNoInteractions(memberDetailRepository);
        }
        
        @Test
        @DisplayName("이메일 인증이 미완료면 예외가 발생한다.")
        void throwsException_whenVerificationTokenDoesNotExist() {
            //given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    MemberData.NAME,
                    "19950101",
                    MemberData.EMAIL,
                    Gender.NORMAL.getValue()
            );

            given(emailVerificationRedisService.existsVerificationToken(request.email()))
                    .willReturn(false);
        	
        	//when
            Throwable throwable = catchThrowable(() -> target.register(request));

        	//then
        	ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(REQUIRED_NOT_EXIST)
                    .hasMessageKey("error.signup.failed");
        }

        @Test
        @DisplayName("제약 조건에 위배되면 예외가 발생한다.")
        void throwsException_whenDuplicationValue() {
        	//given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    MemberData.NAME,
                    "19950101",
                    MemberData.EMAIL,
                    Gender.NORMAL.getValue()
            );

            given(emailVerificationRedisService.existsVerificationToken(request.email()))
                    .willReturn(true);

            willThrow(
                    new DuplicateKeyException("회원번호 중복 예외")
            )
                    .given(memberRepository)
                    .insert(any(Member.class));

        	//when
            Throwable throwable =  catchThrowable(() -> target.register(request));

        	//then
        	ApplicationExceptionAssert.assertThatApplicationException(throwable)
                    .hasErrorCode(CONSTRAINT_VIOLATION)
                    .hasMessageKey("error.signup.failed");

            verifyNoInteractions(memberDetailRepository);
            verify(emailVerificationRedisService, never()).deleteVerificationToken(request.email());
        }

    }

}