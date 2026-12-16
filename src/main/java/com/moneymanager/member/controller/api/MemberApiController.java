package com.moneymanager.member.controller.api;


import com.moneymanager.global.annotation.ApiController;
import com.moneymanager.global.dto.ApiResponse;
import com.moneymanager.member.domain.dto.request.MemberCreateRequest;
import com.moneymanager.member.domain.dto.response.EmailAvailabilityResponse;
import com.moneymanager.member.domain.dto.response.UsernameAvailabilityResponse;
import com.moneymanager.member.service.application.MemberInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 패키지이름    : com.moneymanager.member.controller.api<br>
 * 파일이름       : MemberApiController<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-09-22<br>
 * 역할             : 회원 요청을 처리하는 API 컨트롤러
 * </p>
 */
@ApiController
@RequiredArgsConstructor
@RequestMapping("/api/members")
public class MemberApiController {

    private final MemberInfoService memberInfoService;

    @GetMapping("/username-availability")
    public ResponseEntity<ApiResponse<UsernameAvailabilityResponse>> usernameAvailability(@RequestParam String username) {
        String message = "error.member.username.duplicate";

        UsernameAvailabilityResponse response = memberInfoService.processUsernameVerification(username);
        if(response.available()) {
            message = "success.member.username";
        }

        return ResponseEntity.ok(
                ApiResponse.success(message, response)
        );
    }

    @GetMapping("/email-availability")
    public ResponseEntity<ApiResponse<EmailAvailabilityResponse>> emailAvailability(@RequestParam String email) {
        String message = "error.member.email.duplicate";

        EmailAvailabilityResponse response = memberInfoService.processEmailVerification(email);
        if(response.available()) {
            message = null;
        }

        return ResponseEntity.ok(
                ApiResponse.success(message, response)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<String>> signup(@RequestBody MemberCreateRequest request) {
        memberInfoService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.next("success.member.signup", "/login", request.username()));
    }

}