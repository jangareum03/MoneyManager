package com.moneymanager.member.service.validation;

import com.moneymanager.member.repository.MemberRepository;
import com.moneymanager.support.data.MemberData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.service.validation<br>
 * 파일이름       : MemberDuplicateValidatorTest<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-10-30<br>
 * 역할             : MemberDuplicateValidator 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MemberDuplicateValidator 테스트")
class MemberDuplicateValidatorTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberDuplicateValidator target;

    @Nested
    @DisplayName("이메일 존재 확인 메서드는")
    class ExistenceEmail {

        @Test
        @DisplayName("이메일이 존재하면 true를 반환한다.")
        void returnsTrue_whenEmailExist() {
        	//given
            String email = MemberData.EMAIL;

            given(memberRepository.existsByEmail(email))
                    .willReturn(1);

        	//when
            boolean result = target.existsEmail(email);

        	//then
        	assertThat(result).isTrue();
        }

        @Test
        @DisplayName("이메일이 존재하지 않으면 false을 반환한다.")
        void returnsFalse_whenEmailDoesNotExist() {
            //given
            String email = MemberData.EMAIL;

            given(memberRepository.existsByEmail(email))
                    .willReturn(0);

            //when
            boolean result = target.existsEmail(email);

            //then
            assertThat(result).isFalse();
        }

    }

}