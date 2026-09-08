package com.example.backend.exception;

import com.example.backend.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    private boolean isProduction() {
        return "prod".equalsIgnoreCase(activeProfile);
    }

    private String generateRequestId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 资源不存在: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .code(404)
                .message(ex.getMessage())
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 业务规则违反: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .code(400)
                .message(ex.getMessage())
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(LoginException.class)
    public ResponseEntity<ErrorResponse> handleLoginException(
            LoginException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 登录异常: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .code(401)
                .message(ex.getMessage())
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(UserRegistrationException.class)
    public ResponseEntity<ErrorResponse> handleUserRegistrationException(
            UserRegistrationException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 注册异常: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .code(400)
                .message(ex.getMessage())
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 参数验证失败: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> ErrorResponse.FieldError.builder()
                        .field(error.getField())
                        .message(error.getDefaultMessage())
                        .rejectedValue(error.getRejectedValue())
                        .build())
                .collect(Collectors.toList());

        ErrorResponse response = ErrorResponse.builder()
                .code(400)
                .message("参数验证失败")
                .details(fieldErrors)
                .requestId(requestId)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(java.util.ConcurrentModificationException.class)
    public ResponseEntity<ErrorResponse> handleConcurrentModificationException(
            java.util.ConcurrentModificationException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 并发冲突: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .code(409)
                .message("数据已被其他用户修改，请刷新后重试")
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 参数错误: {} - {}", requestId, request.getRequestURI(), ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .code(400)
                .message(ex.getMessage())
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // Spring Security 的鉴权异常需要重新抛出，交给 ExceptionTranslationFilter 返回 401/403，
    // 否则会被下方泛化的 Exception 处理器拦截并错误地返回 500
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public void handleAccessDeniedException(org.springframework.security.access.AccessDeniedException ex) {
        throw ex;
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public void handleAuthenticationException(org.springframework.security.core.AuthenticationException ex) {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        String requestId = generateRequestId();
        logger.error("[{}] 系统错误: {} - {}", requestId, request.getRequestURI(), ex.getMessage(), ex);
        
        String message = isProduction() 
                ? "系统内部错误，请稍后重试" 
                : "系统内部错误: " + ex.getMessage();
        
        ErrorResponse response = ErrorResponse.builder()
                .code(500)
                .message(message)
                .requestId(requestId)
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}