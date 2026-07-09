package com.shinhan.fx.common.service;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.Session;
import com.shinhan.fx.common.dao.CustomerDAO;
import com.shinhan.fx.common.dto.CustomerDTO;

/** 로그인 처리 서비스. login_id 로 고객을 조회해 세션에 설정한다. */
public class AuthService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    /**
     * login_id 로 로그인. 성공 시 Session 에 고객을 설정하고 DTO 반환.
     * @throws AppException 존재하지 않는 ID 또는 비활성 고객
     */
    public CustomerDTO login(String loginId) {
        if (loginId == null || loginId.isBlank()) {
            throw new AppException("로그인 ID를 입력하세요.");
        }
        CustomerDTO customer = customerDAO.findByLoginId(loginId.trim());
        if (customer == null) {
            throw new AppException("존재하지 않는 로그인 ID 입니다: " + loginId);
        }
        if (!"ACTIVE".equals(customer.getStatusCode())) {
            throw new AppException("사용할 수 없는 고객 상태입니다: " + customer.getStatusCode());
        }
        Session.login(customer);
        return customer;
    }
}
