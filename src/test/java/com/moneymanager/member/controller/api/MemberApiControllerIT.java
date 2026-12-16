package com.moneymanager.member.controller.api;

import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import com.moneymanager.member.enums.Gender;
import com.moneymanager.member.repository.MemberRepository;
import com.moneymanager.support.ControllerIntegrationTest;
import com.moneymanager.support.data.MemberData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.controller.api<br>
 * 파일이름       : MemberApiControllerIT<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-10-09<br>
 * 역할             : MemberApiController 통합 테스트
 * </p>
 */
@Transactional
@DisplayName("계정 자체 요청 테스트")
class MemberApiControllerIT extends ControllerIntegrationTest {

    private final String BASE_URI = "/api/members";

    @Autowired
    private MemberRepository memberRepository;

    @Nested
    @DisplayName("아이디 중복 확인 메서드는")
     class AvailabilityUsername {

        final String URI = BASE_URI + "/username-availability";

        @Test
        @DisplayName("미가입된 아이디는 200 상태코드와 사용 가능 응답을 반환한다.")
        void returns200_whenUsernameDoesNotExist() throws Exception {
        	//given
            String username = "user123";
        	
        	//when
            mockMvc.perform(
                    get(URI)
                            .param("username", username)
            )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").isEmpty())
                    .andExpect(jsonPath("$.message").value("사용 가능한 아이디입니다."))
                    .andExpect(jsonPath("$.data.available").value(true));
        }

        @Test
        @DisplayName("가입된 아이디는 200 상태코드와 사용 불가 응답을 반환한다.")
        void returns200_whenUsernameExists() throws Exception {
        	//given
            String username = MemberData.USERNAME;

        	//when
            mockMvc.perform(
                    get(URI)
                            .param("username", username)
            )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").isEmpty())
                    .andExpect(jsonPath("$.message").value("이미 사용 중인 아이디입니다."))
                    .andExpect(jsonPath("$.data.available").value(false));
        }
        
        @Test
        @DisplayName("유효하지 않은 아이디는 400 상태코드를 반환한다.")
        void returns400_whenUsernameIsInvalid() throws Exception {
        	//given
            String username = "use";
        	
        	//when
            mockMvc.perform(
                    get(URI)
                            .param("username", username)
            )
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_LENGTH"))
                    .andExpect(jsonPath("$.message").value("아이디는 4~15자로 입력해주세요."))
                    .andExpect(jsonPath("$.data").value(nullValue()));
        }

    }


    @Nested
    @DisplayName("이메일 중복 확인 메서드는")
    class AvailabilityEmail {

        final String URI = BASE_URI + "/email-availability";

        @Test
        @DisplayName("미가입된 이메일은 200 상태코드와 사용 가능 응답을 반환한다.")
        void returns200_whenEmailDoesNotExist() throws Exception {
            //given
            String email = "test123@test.com";

            //when
            mockMvc.perform(
                            get(URI)
                                    .param("email", email)
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").isEmpty())
                    .andExpect(jsonPath("$.message").isEmpty())
                    .andExpect(jsonPath("$.data.available").value(true));
        }

        @Test
        @DisplayName("가입된 이메일은 200 상태코드와 사용 불가 응답을 반환한다.")
        void returns200_whenEmailExists() throws Exception {
            //given
            String email = MemberData.EMAIL;

            //when
            mockMvc.perform(
                            get(URI)
                                    .param("email", email)
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").isEmpty())
                    .andExpect(jsonPath("$.message").value("이미 사용 중인 이메일입니다."))
                    .andExpect(jsonPath("$.data.available").value(false));
        }

        @Test
        @DisplayName("유효하지 않은 이메일은 400 상태코드를 반환한다.")
        void returns400_whenEmailIsInvalid() throws Exception {
            //given
            String email = "test123@test";

            //when
            mockMvc.perform(
                            get(URI)
                                    .param("email", email)
                    )
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_FORMAT"))
                    .andExpect(jsonPath("$.message").value("이메일 형식에 맞게 입력해주세요."))
                    .andExpect(jsonPath("$.data").isEmpty());
        }

    }


    @Transactional
    @Nested
    @DisplayName("회원가입 메서드는")
    class Signup {

        final String URI = BASE_URI;

        @Test
        @DisplayName("성공하면 201 응답코드를 반환한다.")
        void returnsCreated_whenSaveSuccessfully() throws Exception {
        	//given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    MemberData.NAME,
                    null,
                    MemberData.EMAIL,
                    Gender.FEMALE.getValue()
            );

        	//when
            mockMvc.perform(
                    post(URI)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
            )
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("회원가입에 성공했습니다."))
                    .andExpect(jsonPath("$.next").value("/login"))
                    .andExpect(jsonPath("$.data").value(MemberData.USERNAME))
                    .andExpect(jsonPath("$.code").isEmpty())
                    .andExpect(jsonPath("$.errors").isEmpty());

        	//then
            assertThat(memberRepository.existsByUsername(request.username())).isTrue();
        }

        @Test
        @Sql(scripts = {
                "/sql/clear-test.sql",
                "/sql/member-test-data.sql"
        })
        @DisplayName("입력값 문제로 실패하면 400 응답코드를 반환한다.")
        void returnsBadRequest_whenRequestIsInvalid() throws Exception {
        	//given
            MemberCreateRequest request = new MemberCreateRequest(
                    MemberData.USERNAME,
                    MemberData.PASSWORD,
                    "no",
                    null,
                    "test01@example.com",
                    Gender.FEMALE.getValue()
            );

        	//when
            mockMvc.perform(
                    post(URI)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
            )
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("회원가입을 진행할 수 없습니다. 입력 정보를 확인한 후 다시 시도해주세요."))
                    .andExpect(jsonPath("$.code").value("REQUIRED_VALUE"))
                    .andExpect(jsonPath("$.errors", hasSize(2)))
                    .andExpect(jsonPath("$.errors[0].field").value("name"))
                    .andExpect(jsonPath("$.errors[0].message").value("이름은 한글만 사용할 수 있습니다."))
                    .andExpect(jsonPath("$.errors[1].field").value("email"))
                    .andExpect(jsonPath("$.errors[1].message").value("이미 사용 중인 이메일입니다."))
                    .andExpect(jsonPath("$.next").isEmpty())
                    .andExpect(jsonPath("$.data").isEmpty());

        	//then
            assertThat(memberRepository.existsByUsername(request.username())).isFalse();
        }

    }

}