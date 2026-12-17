package com.moneymanager.global.util;

import com.moneymanager.global.properties.HmacProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Base64;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.util<br>
 * 파일이름       : HmacGeneratorTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : HmacGenerator 단위 테스트
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HmacGenerator 테스트")
class HmacGeneratorTest {

	@Mock
	private HmacProperties properties;

	@InjectMocks
	private HmacGenerator target;

	private static final String SECRET_KEY = Base64.getEncoder().encodeToString(
			"test-secret-key-123abc456".getBytes()
	);

	@BeforeEach
	void setUp() {
		given(properties.getHmacKey()).willReturn(SECRET_KEY);
	}

	@ParameterizedTest(name = "[{index}] {0} 형식, 입력값: {1}, 해시값: {2}")
	@MethodSource("validValues")
	@DisplayName("정상적인 입력값과 비밀키로 HMAC-SHA256 해시값을 생성한다.")
	void createsHash_whenRequestIsValid(String test, String value, String expectedHash) {
		//when
		String result = target.generate(value);
		
		//then
		assertThat(result)
				.isNotBlank()
				.isEqualTo(expectedHash);
	}

	static Stream<Arguments> validValues() {
		return Stream.of(
				Arguments.of(
						"숫자",
						"123456",
						"+CdgVpgrZzOCFsgPGbA/DX8wGxPFDS762hTz2oHKnAI="
				),
				Arguments.of(
						"한글",
						"강아지가 뛰어다닙니다.",
						"7R7xEPlw1qpXHX/q/mfNOxYrAJsWYi6Td11COvIVFmc="
				),
				Arguments.of(
						"특수문자",
						"!@#$%^&*(",
						"E14NNnM2mF743W3U5akuJDrIfu77LQvPA6z9WVaOcik="
				),
				Arguments.of(
						"영어",
						"test@exampleE.com",
						"GtHWrgKpk/MRmFGasO96Y9ll1hEraYlTeGABs1oenK4="
				)
		);
	}

	@Test
	@DisplayName("동일한 입력값으로 생성하면 동일한 해시값을 반환한다.")
	void returnsHash_whenRequestIsSame() {
		//given
		String value = "123456";
		
		//when
		String first = target.generate(value);
		String second = target.generate(value);

		//then
		assertThat(first).isEqualTo(second);
	}
	
	@Test
	@DisplayName("서로 다른 입력값으로 생성하면 서로 다른 해시값을 반환한다.")
	void returnsHash_whenRequestIsDifferent() {
		//given
		String firstValue = "123456";
		String secondValue = "654321";
		
		//when
		String firstHash = target.generate(firstValue);
		String secondHash = target.generate(secondValue);
		
		//then
		assertThat(firstHash).isNotEqualTo(secondHash);
	}
	
	@Test
	@DisplayName("빈 문자열을 입력하면 해시값을 반환한다.")
	void returnsHash_whenRequestIsBlank() {
		//given
		String value = "";
		
		//when
		String result = target.generate(value);
		
		//then
		assertThat(result)
				.isNotBlank()
				.isEqualTo("SqdrsZBecCJacpCR8GeLCr2hzG4OSVFYKChhWHkUIbM=");
	}
	
	@Test
	@DisplayName("잘못된 비밀키를 사용하면 예외가 발생한다.")
	void throwsException_whenSecretKeyIsInvalid() {
		//given
		given(properties.getHmacKey())
				.willReturn("invalid-base64!");
		
		//when
		assertThatThrownBy(() -> target.generate("123456"))
				.isInstanceOf(IllegalArgumentException.class);
	}

}