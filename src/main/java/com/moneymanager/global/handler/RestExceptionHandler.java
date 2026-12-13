package com.moneymanager.global.handler;

import com.moneymanager.global.annotation.ApiController;
import com.moneymanager.global.dto.ApiResponse;
import com.moneymanager.global.dto.FieldError;
import com.moneymanager.global.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Locale;

/**
 * <p>
 * 패키지이름    : com.moneymanager.global.exception.handler<br>
 * 파일이름       : RestExceptionHandler<br>
 * 작성자          : areum Jang<br>
 * 생성날짜       : 2026-08-23<br>
 * 역할             : API 컨트롤러에서 발생하는 예외를 처리
 * </p>
 */
@RestControllerAdvice(annotations = ApiController.class)
@RequiredArgsConstructor
public class RestExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiResponse<Object>> handleApplicationException(ApplicationException e, Locale locale) {
        ApiResponse<Object> response =
                e.getFieldErrors().isEmpty()
                ? ApiResponse.failure(e.getErrorCode(), getMessage(e.getMessageKey(), locale))
                : ApiResponse.validateFailure(e.getErrorCode(), getMessage(e.getMessageKey(), locale), getFieldErrors(e.getFieldErrors(), locale));


        return ResponseEntity
                .status(e.getErrorCode().getStatus())
                .body(response);
    }

    private String getMessage(String messageKey, Locale locale) {
        if(messageKey == null) {
            return null;
        }

        return messageSource.getMessage(messageKey, null, locale);
    }

    private List<FieldError> getFieldErrors(List<FieldError> errors, Locale locale) {
        return errors.stream()
                .map(error -> new FieldError(
                        error.field(),
                        getMessage(error.message(), locale)
                ))
                .toList();
    }

}