package com.moneymanager.global.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.properties<br>
 * 파일이름       : HmacProperties<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : HMAC-SHA-256에서 사용하는 서버키 설정값 조회
 * </p>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "secret.server")
public class HmacProperties {

	private String hmacKey;

}