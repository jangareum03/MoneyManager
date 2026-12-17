package com.moneymanager.global.util;

import com.moneymanager.global.annotation.WorkStep;
import com.moneymanager.global.properties.HmacProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.utils<br>
 * 파일이름       : HmacGenerator<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-17<br>
 * 역할              : HMAC-SHA-256 으로 해시값 생성
 * </p>
 */
@Component
@RequiredArgsConstructor
public class HmacGenerator {

	private final HmacProperties properties;

	@WorkStep("HMAC-SHA256 해시값 생성")
	public String generate(String value) {
		try{
			byte[] secretKey = Base64.getDecoder().decode(properties.getHmacKey());

			//키 설정
			SecretKeySpec keySpec = new SecretKeySpec(secretKey, "HmacSHA256");

			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(keySpec);

			//입력값
			byte[] inputHash = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));

			return Base64.getEncoder().encodeToString(inputHash);
		}catch (GeneralSecurityException e) {
			throw new IllegalStateException("HMAC 생성 중 오류가 발생했습니다.");
		}
	}

}