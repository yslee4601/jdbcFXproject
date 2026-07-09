package com.shinhan.fx.deposit.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.deposit.dto.FxAccountDTO;

/**
 * FX_ACCOUNT (외화계좌) DAO.
 * 잔액/상태 변경 메서드는 Connection 을 주입받아 트랜잭션에 참여한다.
 */
public class FxAccountDAO {

    private static final String SELECT_COLS =
            "a.fx_account_id, a.customer_id, a.product_id, a.currency_code, c.currency_name, "
          + "p.product_name, a.account_no, a.balance, a.status_code, a.opened_at, a.maturity_date ";

    private static final String FROM_JOIN =
            "FROM FX_ACCOUNT a "
          + "JOIN CURRENCY c ON a.currency_code = c.currency_code "
          + "JOIN FX_DEPOSIT_PRODUCT p ON a.product_id = p.product_id ";

    /** 고객의 외화계좌 목록. */
    public List<FxAccountDTO> findByCustomer(long customerId) {
        String sql = "SELECT " + SELECT_COLS + FROM_JOIN
                   + "WHERE a.customer_id = ? ORDER BY a.fx_account_id";
        List<FxAccountDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("외화계좌 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    /** 단건 조회 (트랜잭션 커넥션 사용 - 잔액/상태 확인). */
    public FxAccountDTO findById(Connection con, long fxAccountId) throws SQLException {
        String sql = "SELECT " + SELECT_COLS + FROM_JOIN + "WHERE a.fx_account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, fxAccountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    /** 외화잔액 증감 (delta 양수=입금, 음수=출금). */
    public int addBalance(Connection con, long fxAccountId, BigDecimal delta) throws SQLException {
        String sql = "UPDATE FX_ACCOUNT SET balance = balance + ? WHERE fx_account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, delta);
            ps.setLong(2, fxAccountId);
            return ps.executeUpdate();
        }
    }

    /** 계좌 상태 변경 (예: CLOSED). */
    public int updateStatus(Connection con, long fxAccountId, String statusCode) throws SQLException {
        String sql = "UPDATE FX_ACCOUNT SET status_code = ? WHERE fx_account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, statusCode);
            ps.setLong(2, fxAccountId);
            return ps.executeUpdate();
        }
    }

    private FxAccountDTO map(ResultSet rs) throws SQLException {
        FxAccountDTO dto = new FxAccountDTO();
        dto.setFxAccountId(rs.getLong("fx_account_id"));
        dto.setCustomerId(rs.getLong("customer_id"));
        dto.setProductId(rs.getLong("product_id"));
        dto.setCurrencyCode(rs.getString("currency_code"));
        dto.setCurrencyName(rs.getString("currency_name"));
        dto.setProductName(rs.getString("product_name"));
        dto.setAccountNo(rs.getString("account_no"));
        dto.setBalance(rs.getBigDecimal("balance"));
        dto.setStatusCode(rs.getString("status_code"));
        dto.setOpenedAt(rs.getDate("opened_at"));
        dto.setMaturityDate(rs.getDate("maturity_date"));
        return dto;
    }
}
