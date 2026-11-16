package com.moneymanager.member.service.email.generator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.service.generator<br>
 * 파일이름       : EmailVerificationCodeGeneratorTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-16<br>
 * 역할              : EmailVerificationCodeGenerator 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailVerificationCodeGenerator 테스트")
class EmailVerificationCodeGeneratorTest {

	@Mock
	private SecureRandom secureRandom;

	@InjectMocks
	private EmailVerificationCodeGenerator target;

	@Test
	@DisplayName("6자리 숫자로 구성된 인증코드가 생성된다.")
	void createsCode() {
		//when
		String result = target.generate();

		//then
		assertThat(result)
				.matches("\\d{6}");
	}

	@Test
	@DisplayName("인증코드를 생성할 때마다 새로운 인증코드를 생성한다.")
	void createsNewCode_whenCreateSuccessfully() {
		//when
		String first = target.generate();
		String second = target.generate();
		
		//then
		assertThat(first).isNotEqualTo(second);
	}
	
}