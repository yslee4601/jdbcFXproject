package com.shinhan.fx.common;

import com.shinhan.fx.common.dto.CustomerDTO;

/**
 * 로그인된 고객 세션. (콘솔 단일 사용자이므로 정적 보관)
 */
public class Session {

    private static CustomerDTO loginCustomer;

    private Session() {
    }

    public static void login(CustomerDTO customer) {
        loginCustomer = customer;
    }

    public static void logout() {
        loginCustomer = null;
    }

    public static boolean isLoggedIn() {
        return loginCustomer != null;
    }

    public static CustomerDTO getCustomer() {
        return loginCustomer;
    }

    public static long getCustomerId() {
        if (loginCustomer == null) {
            throw new IllegalStateException("로그인이 필요합니다.");
        }
        return loginCustomer.getCustomerId();
    }
}
