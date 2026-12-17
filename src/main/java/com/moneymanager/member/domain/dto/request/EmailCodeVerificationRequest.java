package com.moneymanager.member.domain.dto.request;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.domain.dto.request<br>
 * 파일이름       : EmailCodeVerificationRequest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-21<br>
 * 역할              : 이메일 인증번호 검증 요청을 담은 요청 DTO
 * </p>
 */
public record EmailCodeVerificationRequest(String email, String code) {
}