package com.shinhan.fx.common.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.dto.AccountDTO;

/**
 * ACCOUNT(원화 결제계좌) DAO.
 * 잔액 변경 메서드는 Connection 을 주입받아 Service 트랜잭션에 참여한다.
 */
public class AccountDAO {

    /** 고객의 원화계좌 목록. */
    public List<AccountDTO> findByCustomer(long customerId) {
        String sql = "SELECT account_id, customer_id, account_no, balance, status_code "
                   + "FROM ACCOUNT WHERE customer_id = ? ORDER BY account_id";
        List<AccountDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("원화계좌 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    /** 단건 조회 (주어진 커넥션 사용 - 트랜잭션 내 잔액 확인용). */
    public AccountDTO findById(Connection con, long accountId) throws SQLException {
        String sql = "SELECT account_id, customer_id, account_no, balance, status_code "
                   + "FROM ACCOUNT WHERE account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    /**
     * 잔액 증감 (delta 양수=입금, 음수=출금). 트랜잭션 커넥션을 주입받는다.
     * @return 갱신된 행 수
     */
    public int addBalance(Connection con, long accountId, BigDecimal delta) throws SQLException {
        String sql = "UPDATE ACCOUNT SET balance = balance + ? WHERE account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, delta);
            ps.setLong(2, accountId);
            return ps.executeUpdate();
        }
    }

    private AccountDTO map(ResultSet rs) throws SQLException {
        AccountDTO dto = new AccountDTO();
        dto.setAccountId(rs.getLong("account_id"));
        dto.setCustomerId(rs.getLong("customer_id"));
        dto.setAccountNo(rs.getString("account_no"));
        dto.setBalance(rs.getBigDecimal("balance"));
        dto.setStatusCode(rs.getString("status_code"));
        return dto;
    }
}
