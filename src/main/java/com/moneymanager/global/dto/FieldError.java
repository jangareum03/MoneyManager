package com.moneymanager.global.dto;

/**
 * <p>
 * 패키지이름   : com.moneymanager.global.dto<br>
 * 파일이름       : FieldError<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-14<br>
 * 역할              : 필드 오류 정보를 담은 DTO
 * </p>
 */
public record FieldError(
		String field,
		String message
) {
}