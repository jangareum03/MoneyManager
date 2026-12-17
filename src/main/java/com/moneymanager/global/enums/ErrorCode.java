package com.moneymanager.global.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * <p>
 * 패키지이름    : com.moneymanager.exception.code<br>
 * 파일이름       : ErrorCode<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-06-30<br>
 * 역할             : 오류 코드 정의
 * </p>
 */
@Getter
public enum ErrorCode {
	/** 요청 오류 **/
	REQUIRED_NOT_EXIST("001", "요청객체 없음", HttpStatus.BAD_REQUEST),
	REQUIRED_VALUE("002", "필수값 누락",  HttpStatus.BAD_REQUEST),
	INVALID_FORMAT("003", "형식 불일치", HttpStatus.BAD_REQUEST),
	INVALID_LENGTH("006", "허용길이 초과",  HttpStatus.BAD_REQUEST),
	MISMATCH("007", "불일치", HttpStatus.UNPROCESSABLE_ENTITY),
	/**데이터 오류*/
	DUPLICATE_DATA("101", "중복 데이터", HttpStatus.CONFLICT),
	DATA_EXPIRED("105", "데이터 만료", HttpStatus.GONE),
	/**정책 오류 */
	LIMIT_EXCEEDED("402", "제한 초과", HttpStatus.UNPROCESSABLE_ENTITY),
	/**외부API 오류*/
	API_ERROR("600", "API 오류", HttpStatus.BAD_GATEWAY),
	API_REJECTED("605", "API 요청 거부", HttpStatus.UNPROCESSABLE_ENTITY),
	/** DB 오류 */
	CONSTRAINT_VIOLATION("706", "제약조건 위반", HttpStatus.CONFLICT),
	/**기타 오류*/
	INTERNAL_SERVER_ERROR("900", "내부서버 오류", HttpStatus.INTERNAL_SERVER_ERROR);

	private final String code;
	private final String reason;
	private final HttpStatus status;

	ErrorCode(String code, String reason, HttpStatus status) {
		this.code = code;
		this.reason = reason;
		this.status = status;
	}

}