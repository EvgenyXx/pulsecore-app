package ru.pulsecore.app.shared.exception.handler;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.pulsecore.app.shared.exception.BaseException;
import ru.pulsecore.app.shared.exception.dto.ErrorResponse;
import ru.pulsecore.app.shared.exception.factory.ErrorResponseFactory;
import ru.pulsecore.app.shared.exception.helper.ValidationExceptionHelper;

import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String REMEMBER_ME_COOKIE = "remember-me";

    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleAsyncRequestNotUsable(AsyncRequestNotUsableException e) {
        log.debug("Клиент прервал соединение: {}", e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Void> handleMaxSize(MaxUploadSizeExceededException ex) {
        log.warn("Файл превышает лимит: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Void> handleMultipart(MultipartException ex) {
        log.warn("Multipart error: {}", ex.getMessage());
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("405 {} {} -> {}", e.getMethod(), e.getMessage(), e.getSupportedHttpMethods());
        return ErrorResponseFactory.build(HttpStatus.METHOD_NOT_ALLOWED, "Метод не поддерживается");
    }

    @ExceptionHandler(ClientAbortException.class)
    public void handleClientAbort(ClientAbortException e) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        String message = ValidationExceptionHelper.extractMessage(e);
        log.warn("Ошибка валидации: {}", message);
        return ErrorResponseFactory.build(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBase(BaseException e, HttpServletRequest request) {
        log.warn("{} {} -> {} (HTTP {})", request.getMethod(), request.getRequestURI(),
                e.getMessage(), e.getStatus().value());
        return ErrorResponseFactory.build(e);
    }

    /**
     * 401 — сюда прилетает, когда аутентификация не удалась
     * (нет куки, кука невалидна, сессия истекла, remember-me не сработал).
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException e,
                                                              HttpServletRequest request) {
        logAuthDiagnostics("AUTHENTICATION FAILED (401)", request, e);
        return ErrorResponseFactory.build(HttpStatus.UNAUTHORIZED, "Не авторизован");
    }

    /**
     * 403 — аутентификация прошла, но прав не хватает.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException e,
                                                            HttpServletRequest request) {
        logAuthDiagnostics("ACCESS DENIED (403)", request, e);
        return ErrorResponseFactory.build(HttpStatus.FORBIDDEN, "Доступ запрещён");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception e, HttpServletRequest request) {
        log.error("Внутренняя ошибка: {} {}", request.getMethod(), request.getRequestURI(), e);
        return ErrorResponseFactory.build(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера");
    }

    // ===== Диагностика аутентификации =====

    private void logAuthDiagnostics(String title, HttpServletRequest request, Exception e) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String cookies = formatCookies(request.getCookies());
        boolean hasRememberMe = hasCookie(request, REMEMBER_ME_COOKIE);
        boolean hasSessionCookie = request.getRequestedSessionId() != null;

        log.warn("""
                        {} 
                          method={} uri={}
                          exception={}: {}
                          auth={}
                          sessionId={} sessionCookiePresent={} sessionValid={}
                          rememberMeCookiePresent={}
                          cookies=[{}]
                          origin={} referer={}
                          userAgent={}
                          xForwardedFor={} xForwardedProto={} host={}
                        """,
                title,
                request.getMethod(),
                request.getRequestURI(),
                e.getClass().getSimpleName(), e.getMessage(),
                auth == null ? "null" : auth.getClass().getSimpleName()
                        + " principal=" + auth.getPrincipal()
                        + " authenticated=" + auth.isAuthenticated()
                        + " authorities=" + auth.getAuthorities(),
                request.getRequestedSessionId(),
                hasSessionCookie,
                request.isRequestedSessionIdValid(),
                hasRememberMe,
                cookies,
                request.getHeader("Origin"),
                request.getHeader("Referer"),
                request.getHeader("User-Agent"),
                request.getHeader("X-Forwarded-For"),
                request.getHeader("X-Forwarded-Proto"),
                request.getHeader("Host")
        );
    }

    private boolean hasCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return false;
        return Arrays.stream(cookies).anyMatch(c -> name.equals(c.getName()));
    }

    private String formatCookies(Cookie[] cookies) {
        if (cookies == null || cookies.length == 0) return "none";
        return Arrays.stream(cookies)
                .map(c -> {
                    String value = c.getValue();
                    // не светим полное значение токена в логах
                    String safe = value == null ? "null"
                            : (value.length() > 12 ? value.substring(0, 12) + "..." : value);
                    return c.getName() + "=" + safe
                            + " (path=" + c.getPath()
                            + ", domain=" + c.getDomain()
                            + ", secure=" + c.getSecure()
                            + ", httpOnly=" + c.isHttpOnly()
                            + ", maxAge=" + c.getMaxAge() + ")";
                })
                .collect(Collectors.joining("; "));
    }
}