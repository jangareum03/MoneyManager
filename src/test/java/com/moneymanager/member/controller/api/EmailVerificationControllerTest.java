package com.moneymanager.member.controller.api;

import com.moneymanager.global.exception.ApplicationException;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.member.service.application.MemberEmailService;
import com.moneymanager.support.ControllerUnitTest;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import static com.moneymanager.global.enums.ErrorCode.LIMIT_EXCEEDED;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.controller.api<br>
 * 파일이름       : EmailVerificationControllerTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-20<br>
 * 역할              : EmailVerificationController 단위 테스트
 * </p>
 */
@WebMvcTest(controllers = EmailVerificationApiController.class)
@DisplayName("이메일 인증 요청 테스트")
class EmailVerificationControllerTest extends ControllerUnitTest {

	private final String BASE_URI = "/api/email-verifications";

	@MockBean
	private MemberEmailService memberEmailService;

	@Nested
	@DisplayName("이메일 인증 전송은")
	class EmailVerification {

		private final String URI = BASE_URI;
		
		@Test
		@DisplayName("성공 시  HTTP 200 상태코드를 반환한다.")
		void returns200_whenSuccessfully() throws Exception {
			//given
			EmailSendRequest request = new EmailSendRequest(MemberTestData.DEFAULT_EMAIL);

			//when & then
			mockMvc.perform(
					post(URI)
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(request))
			)
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.message").exists())
					.andExpect(jsonPath("$.code").isEmpty())
					.andExpect(jsonPath("$.data").isEmpty());
			
			verify(memberEmailService).processEmailVerification(request);
		}

		@Test
		@DisplayName("이메일 발송에 실패하면 HTTP 상태코드를 반환한다.")
		void returns_whenFail() throws Exception {
			//given
			EmailSendRequest request = new EmailSendRequest(MemberTestData.DEFAULT_EMAIL);

			willThrow(
					new ApplicationException(LIMIT_EXCEEDED, "error.member.email.exceed")
			)
					.given(memberEmailService)
					.processEmailVerification(request);

			//when & then
			mockMvc.perform(
					post(URI)
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(request))
			)
					.andExpect(status().isUnprocessableEntity())
					.andExpect(jsonPath("$.code").value("LIMIT_EXCEEDED"))
					.andExpect(jsonPath("$.message").exists())
					.andExpect(jsonPath("$.data").isEmpty());

			verify(memberEmailService).processEmailVerification(request);
		}
		
	}

}