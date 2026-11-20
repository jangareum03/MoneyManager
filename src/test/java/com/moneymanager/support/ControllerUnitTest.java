package com.moneymanager.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moneymanager.global.security.config.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * <p>
 * 패키지이름   : com.moneymanager.support<br>
 * 파일이름       : ControllerUnitTest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-20<br>
 * 역할              : 컨트롤러 단위 테스트 클래스
 * </p>
 */
@Import(SecurityConfig.class)
public abstract class ControllerUnitTest {

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	protected ObjectMapper objectMapper;

}