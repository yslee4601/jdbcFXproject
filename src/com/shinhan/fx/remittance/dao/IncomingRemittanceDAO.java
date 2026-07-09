package com.shinhan.fx.remittance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.remittance.dto.IncomingRemittanceDTO;

/** FX_INCOMING_REMITTANCE (받을 외화송금) DAO. */
public class IncomingRemittanceDAO {

    private static final String SELECT_COLS =
            "i.incoming_id, i.customer_id, i.fx_account_id, fa.account_no, i.currency_code, "
          + "i.fx_amount, i.sender_name, i.sender_bank, i.status_code, i.received_at ";

    private static final String FROM_JOIN =
            "FROM FX_INCOMING_REMITTANCE i "
          + "JOIN FX_ACCOUNT fa ON i.fx_account_id = fa.fx_account_id ";

    /** 고객의 입금대기(PENDING) 받을송금 목록. */
    public List<IncomingRemittanceDTO> findPendingByCustomer(long customerId) {
        String sql = "SELECT " + SELECT_COLS + FROM_JOIN
                   + "WHERE i.customer_id = ? AND i.status_code = 'PENDING' "
                   + "ORDER BY i.received_at DESC, i.incoming_id DESC";
        List<IncomingRemittanceDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("받을송금 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    /** 단건 조회 (트랜잭션 커넥션 사용). */
    public IncomingRemittanceDTO findById(Connection con, long incomingId) throws SQLException {
        String sql = "SELECT " + SELECT_COLS + FROM_JOIN + "WHERE i.incoming_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, incomingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    /** 상태 변경 (PENDING → CREDITED). */
    public int updateStatus(Connection con, long incomingId, String statusCode) throws SQLException {
        String sql = "UPDATE FX_INCOMING_REMITTANCE SET status_code = ? WHERE incoming_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, statusCode);
            ps.setLong(2, incomingId);
            return ps.executeUpdate();
        }
    }

    private IncomingRemittanceDTO map(ResultSet rs) throws SQLException {
        IncomingRemittanceDTO dto = new IncomingRemittanceDTO();
        dto.setIncomingId(rs.getLong("incoming_id"));
        dto.setCustomerId(rs.getLong("customer_id"));
        dto.setFxAccountId(rs.getLong("fx_account_id"));
        dto.setFxAccountNo(rs.getString("account_no"));
        dto.setCurrencyCode(rs.getString("currency_code"));
        dto.setFxAmount(rs.getBigDecimal("fx_amount"));
        dto.setSenderName(rs.getString("sender_name"));
        dto.setSenderBank(rs.getString("sender_bank"));
        dto.setStatusCode(rs.getString("status_code"));
        dto.setReceivedAt(rs.getTimestamp("received_at"));
        return dto;
    }
}
