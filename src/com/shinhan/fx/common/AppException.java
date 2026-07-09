package com.shinhan.fx.common;

/**
 * 비즈니스 예외 (잔액 부족, 유효하지 않은 입력 등).
 * Service 계층에서 던지면 Controller/View 에서 잡아 한글 메시지로 안내한다.
 */
public class AppException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
