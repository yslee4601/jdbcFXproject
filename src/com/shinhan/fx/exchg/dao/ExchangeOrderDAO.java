package com.shinhan.fx.exchg.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.exchg.dto.ExchangeOrderDTO;

/** FX_EXCHANGE_ORDER (인터넷 환전 신청) DAO. */
public class ExchangeOrderDAO {

    /**
     * 환전 신청 등록 (트랜잭션 커넥션 사용).
     * @return 생성된 order_id
     */
    public long insert(Connection con, ExchangeOrderDTO dto) throws SQLException {
        String sql = "INSERT INTO FX_EXCHANGE_ORDER "
                   + "(order_id, customer_id, currency_code, withdrawal_account_id, receive_branch_code, "
                   + " fx_amount, applied_rate, krw_amount, receive_method_code, receive_date, status_code) "
                   + "VALUES (SEQ_EXG_ORDER.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'REQUESTED')";
        try (PreparedStatement ps = con.prepareStatement(sql, new String[] {"order_id"})) {
            ps.setLong(1, dto.getCustomerId());
            ps.setString(2, dto.getCurrencyCode());
            ps.setLong(3, dto.getWithdrawalAccountId());
            if (dto.getReceiveBranchCode() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, dto.getReceiveBranchCode());
            }
            ps.setBigDecimal(5, dto.getFxAmount());
            ps.setBigDecimal(6, dto.getAppliedRate());
            ps.setBigDecimal(7, dto.getKrwAmount());
            ps.setString(8, dto.getReceiveMethodCode());
            if (dto.getReceiveDate() == null) {
                ps.setNull(9, Types.DATE);
            } else {
                ps.setDate(9, dto.getReceiveDate());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("환전 주문 ID 생성 실패");
    }

    /** 고객의 환전 신청 내역 (최신순). */
    public List<ExchangeOrderDTO> findByCustomer(long customerId) {
        String sql = "SELECT o.order_id, o.customer_id, o.currency_code, c.currency_name, "
                   + "o.withdrawal_account_id, a.account_no, o.receive_branch_code, b.branch_name, "
                   + "o.fx_amount, o.applied_rate, o.krw_amount, o.receive_method_code, "
                   + "o.receive_date, o.status_code, o.requested_at "
                   + "FROM FX_EXCHANGE_ORDER o "
                   + "JOIN CURRENCY c ON o.currency_code = c.currency_code "
                   + "JOIN ACCOUNT a ON o.withdrawal_account_id = a.account_id "
                   + "LEFT JOIN BRANCH b ON o.receive_branch_code = b.branch_code "
                   + "WHERE o.customer_id = ? ORDER BY o.requested_at DESC, o.order_id DESC";
        List<ExchangeOrderDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("환전 신청내역 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    private ExchangeOrderDTO map(ResultSet rs) throws SQLException {
        ExchangeOrderDTO dto = new ExchangeOrderDTO();
        dto.setOrderId(rs.getLong("order_id"));
        dto.setCustomerId(rs.getLong("customer_id"));
        dto.setCurrencyCode(rs.getString("currency_code"));
        dto.setCurrencyName(rs.getString("currency_name"));
        dto.setWithdrawalAccountId(rs.getLong("withdrawal_account_id"));
        dto.setWithdrawalAccountNo(rs.getString("account_no"));
        dto.setReceiveBranchCode(rs.getString("receive_branch_code"));
        dto.setBranchName(rs.getString("branch_name"));
        dto.setFxAmount(rs.getBigDecimal("fx_amount"));
        dto.setAppliedRate(rs.getBigDecimal("applied_rate"));
        dto.setKrwAmount(rs.getBigDecimal("krw_amount"));
        dto.setReceiveMethodCode(rs.getString("receive_method_code"));
        dto.setReceiveDate(rs.getDate("receive_date"));
        dto.setStatusCode(rs.getString("status_code"));
        dto.setRequestedAt(rs.getTimestamp("requested_at"));
        return dto;
    }
}
