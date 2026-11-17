package com.moneymanager.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.properties<br>
 * 파일이름       : VerificationCodeProperties<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : 이메일 인증 코드에서 사용하는 만료시간 조회
 * </p>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "verification.code")
public class VerificationCodeProperties {

	private Duration ttl;

}