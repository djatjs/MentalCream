package com.mentalcream.demo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "요청한 기록을 찾을 수 없어요."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGlobalException(Exception ex) {
        // 입력 검증 실패·잘못된 파라미터 등 Spring 표준 예외는 원래 상태 코드(4xx)를 유지
        if (ex instanceof ErrorResponse errorResponse && errorResponse.getStatusCode().is4xxClientError()) {
            log.warn("Client error: {}", ex.getMessage());
            return ResponseEntity.status(errorResponse.getStatusCode())
                    .body(Map.of("message", "입력 내용을 다시 확인해 주세요."));
        }
        // 내부 원인은 서버 로그에만 남기고 사용자에게는 노출하지 않음
        log.error("Unhandled error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "일시적인 오류가 발생했어요. 잠시 후 다시 시도해 주세요."));
    }
}
