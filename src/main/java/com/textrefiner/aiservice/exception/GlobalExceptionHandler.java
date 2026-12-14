package com.textrefiner.aiservice.exception;

import com.textrefiner.aiservice.dto.common.ErrorResponse;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.SocketTimeoutException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 1. 외부 API(Gemini) 통신 에러: 타임아웃 504, 혼잡/장애 503, 그 밖(키 오류 등 우리 쪽 요청 문제) 502
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleFeignException(FeignException e) {
        log.error("Gemini 호출 실패. status={}, type={}", e.status(), e.getClass().getSimpleName());

        if (isReadTimeout(e.getCause())) {
            return error(HttpStatus.GATEWAY_TIMEOUT, "AI 서비스 응답이 지연되고 있습니다. 잠시 후 다시 시도해주세요.");
        }
        if (e.status() == -1 || e.status() == 429 || e.status() >= 500) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, "현재 AI 서비스가 혼잡하거나 지연되고 있습니다. 잠시 후 다시 시도해주세요.");
        }
        return error(HttpStatus.BAD_GATEWAY, "AI 서비스 호출에 실패했습니다.");
    }

    @ExceptionHandler(AiGenerationException.class)
    public ResponseEntity<ErrorResponse> handleGeneration(AiGenerationException e) {
        return error(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    // 2. 그 외 예상치 못한 모든 에러 (내부 메시지는 로그로만)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception e) {
        log.error("처리하지 못한 예외", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");
    }

    // 입력값 검증 실패: 첫 번째 메시지를 전달
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return handleExceptionInternal(ex, new ErrorResponse(status.value(), message), headers, status, request);
    }

    // 잘못된 JSON, 없는 주소, 지원하지 않는 메서드 등 스프링 MVC 표준 예외도 같은 형식으로 응답
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        // 직렬화 실패처럼 부모 클래스가 처리하는 5xx도 원인을 남긴다
        if (status.is5xxServerError()) {
            log.error("처리하지 못한 예외", ex);
        }
        Object response = body instanceof ErrorResponse ? body : new ErrorResponse(status.value(), defaultMessage(status));
        return new ResponseEntity<>(response, headers, status);
    }

    // 연결 타임아웃도 SocketTimeoutException이지만 "연결 불가(503)"로 본다
    private static boolean isReadTimeout(Throwable cause) {
        return cause instanceof SocketTimeoutException
                && !String.valueOf(cause.getMessage()).toLowerCase().startsWith("connect");
    }

    private static String defaultMessage(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> "요청하신 주소를 찾을 수 없습니다.";
            case 405 -> "지원하지 않는 요청 방식입니다.";
            case 415 -> "지원하지 않는 Content-Type입니다.";
            default -> status.is4xxClientError() ? "요청 형식이 올바르지 않습니다." : "서버 내부 오류가 발생했습니다.";
        };
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message));
    }
}
