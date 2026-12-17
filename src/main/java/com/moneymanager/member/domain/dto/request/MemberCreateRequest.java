package com.moneymanager.member.domain.dto.request;

/**
 * <p>
 * 패키지이름   : com.moneymanager.member.domain.dto.request<br>
 * 파일이름       : MemberCreateRequest<br>
 * 작성자           : areum Jang<br>
 * 생성날짜       : 2026-12-13<br>
 * 역할              : 회원 정보를 담은 생성 요청
 * </p>
 */
public record MemberCreateRequest(String username, String password, String name, String birth, String email, String gender) {
}