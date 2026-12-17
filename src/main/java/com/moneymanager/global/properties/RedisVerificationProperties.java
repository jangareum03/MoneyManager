package com.moneymanager.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.properties<br>
 * 파일이름       : RedisVerificationProperties<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : 이메일 인증에서 필요한 Redis 설정
 * </p>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "redis.key.verification")
public class RedisVerificationProperties {

	private Expiration expiration;
	private Limit limit;

	@Getter
	@Setter
	public static class Expiration {
		private Duration code;
		private Duration send;
		private Duration block;
		private Duration token;
	}

	@Getter
	@Setter
	public static class Limit {
		private Integer max;
	}

}