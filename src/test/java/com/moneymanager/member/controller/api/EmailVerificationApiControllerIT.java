package com.moneymanager.member.controller.api;


import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.moneymanager.member.domain.dto.request.EmailCodeVerificationRequest;
import com.moneymanager.member.domain.dto.request.EmailSendRequest;
import com.moneymanager.support.ControllerIntegrationTest;
import com.moneymanager.support.data.MemberTestData;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.internet.MimeMessage;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.controller.api<br>
 * 파일이름       : EmailVerificationApiControllerIT<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : EmailVerificationApiController 통합 테스트
 * </p>
 */
@Transactional
@DisplayName("이메일 인증 요청 테스트")
class EmailVerificationApiControllerIT extends ControllerIntegrationTest {

	private final String BASE_URI = "/api/email-verifications";

	@Autowired
	private RedisTemplate<String, String> redisTemplate;

	@RegisterExtension
	private final GreenMailExtension greenMail =
			new GreenMailExtension(ServerSetupTest.SMTP)
					.withConfiguration(
							GreenMailConfiguration.aConfig()
									.withUser("test@test.com", "test1234")
					);

	@AfterEach
	void tearDown() {
		Set<String> keys =  redisTemplate.keys("email:verification:*");

		if(!keys.isEmpty()) {
			redisTemplate.delete(keys);
		}
	}

	@Nested
	@DisplayName("이메일 인증번호 전송 요청은")
	class EmailVerification {

		final String URI = BASE_URI;

		String redisKeyByCode = "email:verification:code:" + MemberTestData.DEFAULT_EMAIL;
		String redisKeyBySend = "email:verification:send:" + MemberTestData.DEFAULT_EMAIL;

		@Test
		@DisplayName("이메일로 인증번호를 전송하고 Redis에 저장한다.")
		void sendsCode_whenEmailExist() throws Exception {
			//given
			EmailSendRequest request =
					new EmailSendRequest(MemberTestData.DEFAULT_EMAIL);

			//when
			mockMvc.perform(
							post(URI)
									.contentType(MediaType.APPLICATION_JSON)
									.content(objectMapper.writeValueAsString(request))
					)
					.andExpect(status().isOk());

			//then
			//1. 이메일 수신 확인
			assertThat(greenMail.waitForIncomingEmail(5000, 1)).isTrue();

			MimeMessage[] receivedMessages = greenMail.getReceivedMessages();

			assertThat(receivedMessages).hasSize(1);

			//2. 메일 제목 확인
			MimeMessage message = receivedMessages[0];

			assertThat(message.getSubject()).contains("돈매니저", "인증번호");

			//3. 메일 본문에 인증번호 포함 확인
			String emailBody = GreenMailUtil.getBody(message);
			Matcher matcher = Pattern.compile("\\b\\d{6}\\b").matcher(emailBody);

			assertThat(matcher.find()).isTrue();

			//4. Redis 인증코드 저장 확인
			assertThat(redisTemplate.opsForValue().get(redisKeyByCode)).isNotNull();
			assertThat(redisTemplate.getExpire(redisKeyByCode)).isNotNull().isPositive();

			//5. Redis 전송횟수 증가 확인
			assertThat(redisTemplate.opsForValue().get(redisKeyBySend))
					.isNotNull()
					.isEqualTo("1");
		}

		@Test
		@DisplayName("인증번호 전송 횟수를 초과하면 전송에 실패한다.")
		void fails_whenLimitExceeded() throws Exception {
			//given
			EmailSendRequest request =
					new EmailSendRequest(MemberTestData.DEFAULT_EMAIL);

			String redisKeyByBlock = "email:verification:block:" + MemberTestData.DEFAULT_EMAIL;

			//when
			mockMvc.perform(
							post(URI)
									.contentType(MediaType.APPLICATION_JSON)
									.content(objectMapper.writeValueAsString(request))
					)
					.andExpect(status().isOk());

			//then
			mockMvc.perform(
							post(URI)
									.contentType(MediaType.APPLICATION_JSON)
									.content(objectMapper.writeValueAsString(request))
					)
					.andExpect(status().isUnprocessableEntity());

			assertThat(greenMail.getReceivedMessages()).hasSize(1);

			//Redis 만료키 저장 확인
			assertThat(redisTemplate.opsForValue().get(redisKeyByBlock))
					.isNotNull()
					.isEqualTo("BLOCKED");

			assertThat(redisTemplate.getExpire(redisKeyByBlock)).isNotNull().isPositive();
		}

	}

	@Nested
	@DisplayName("이메ㅐ일 인증번호 검증 요청은")
	class EmailCodeVerification {

		final String URI = BASE_URI + "/confirmations";

		final String email = MemberTestData.DEFAULT_EMAIL;
		String verificationCode;

		@BeforeEach
		void setUp() throws Exception {
			greenMail.purgeEmailFromAllMailboxes();

			EmailSendRequest request = new EmailSendRequest(email);

			//이메일 인증 요청 API 호출
			requestEmailVerification(request);

			verificationCode = extractVerificationCode();
		}
		
		@Test
		@DisplayName("인증코드가 일치하면 검증에 성공한다.")
		void success_whenEmailCodeIsMatches() throws Exception {
			//given
			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(email, verificationCode);
			
			//when & then
			mockMvc.perform(
					post(URI)
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(request))
			)
					.andExpect(status().isOk());
		}
		
		@Test
		@DisplayName("인증코드가 불일치하면 검증에 실패한다.")
		void fail_whenEmailCodeDostNotMatch() throws Exception {
			//given
			EmailCodeVerificationRequest request = new EmailCodeVerificationRequest(email, "009999");
			
			//when
			mockMvc.perform(
					post(URI)
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(request))
			)
					.andExpect(status().isUnprocessableEntity());
		}

		private void requestEmailVerification(EmailSendRequest request) throws Exception {
			mockMvc.perform(
					post("/api/email-verifications")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(request))
			)
					.andExpect(status().isOk());
		}

		private String extractVerificationCode() throws Exception {
			MimeMessage[] receivedMessages = greenMail.getReceivedMessages();

			MimeMessage message = receivedMessages[receivedMessages.length - 1];

			String context = (String) message.getContent();

			Matcher match = Pattern.compile("<div[^>]*>\\s*(\\d{6})\\s*</div>")
					.matcher(context);

			if(!match.find()) {
				throw new IllegalStateException("인증코드가 없습니다.");
			}

			return match.group(1);
		}

	}
}