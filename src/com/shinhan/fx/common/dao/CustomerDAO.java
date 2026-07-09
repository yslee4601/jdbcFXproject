package com.shinhan.fx.common.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.dto.CustomerDTO;

/** CUSTOMER 테이블 접근 DAO. SQL 은 이 계층에만 존재한다. */
public class CustomerDAO {

    /** login_id 로 고객 1명 조회. 없으면 null. */
    public CustomerDTO findByLoginId(String loginId) {
        String sql = "SELECT customer_id, name, login_id, status_code, created_at "
                   + "FROM CUSTOMER WHERE login_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, loginId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("고객 조회 실패: " + e.getMessage(), e);
        }
        return null;
    }

    private CustomerDTO map(ResultSet rs) throws SQLException {
        CustomerDTO dto = new CustomerDTO();
        dto.setCustomerId(rs.getLong("customer_id"));
        dto.setName(rs.getString("name"));
        dto.setLoginId(rs.getString("login_id"));
        dto.setStatusCode(rs.getString("status_code"));
        dto.setCreatedAt(rs.getDate("created_at"));
        return dto;
    }
}
