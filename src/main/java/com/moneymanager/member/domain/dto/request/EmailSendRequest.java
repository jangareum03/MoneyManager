package com.moneymanager.member.domain.dto.request;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.domain.dto.request<br>
 * 파일이름       : EmailSendRequest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-11-20<br>
 * 역할              : 인증할 이메일을 담은 요청 클래스
 * </p>
 */
public record EmailSendRequest(String email) {
}