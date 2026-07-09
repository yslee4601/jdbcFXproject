package com.shinhan.fx.remittance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.remittance.dto.RemittanceDTO;

/** FX_REMITTANCE (해외송금) DAO. */
public class RemittanceDAO {

    /** 송금 등록 (트랜잭션 커넥션 사용). @return 생성된 remittance_id */
    public long insert(Connection con, RemittanceDTO dto) throws SQLException {
        String sql = "INSERT INTO FX_REMITTANCE "
                   + "(remittance_id, customer_id, beneficiary_id, currency_code, withdrawal_account_id, "
                   + " fx_amount, applied_rate, krw_amount, send_fee, cable_charge, purpose_code, status_code) "
                   + "VALUES (SEQ_REMIT.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'REQUESTED')";
        try (PreparedStatement ps = con.prepareStatement(sql, new String[] {"remittance_id"})) {
            ps.setLong(1, dto.getCustomerId());
            ps.setLong(2, dto.getBeneficiaryId());
            ps.setString(3, dto.getCurrencyCode());
            ps.setLong(4, dto.getWithdrawalAccountId());
            ps.setBigDecimal(5, dto.getFxAmount());
            ps.setBigDecimal(6, dto.getAppliedRate());
            ps.setBigDecimal(7, dto.getKrwAmount());
            ps.setBigDecimal(8, dto.getSendFee());
            ps.setBigDecimal(9, dto.getCableCharge());
            ps.setString(10, dto.getPurposeCode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("송금 ID 생성 실패");
    }

    /** 고객의 외화송금 내역 (최신순). */
    public List<RemittanceDTO> findByCustomer(long customerId) {
        String sql = "SELECT r.remittance_id, r.customer_id, r.beneficiary_id, b.beneficiary_name, "
                   + "r.currency_code, r.withdrawal_account_id, r.fx_amount, r.applied_rate, r.krw_amount, "
                   + "r.send_fee, r.cable_charge, r.purpose_code, r.status_code, r.requested_at "
                   + "FROM FX_REMITTANCE r "
                   + "JOIN FX_REMITTANCE_BENEFICIARY b ON r.beneficiary_id = b.beneficiary_id "
                   + "WHERE r.customer_id = ? ORDER BY r.requested_at DESC, r.remittance_id DESC";
        List<RemittanceDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RemittanceDTO dto = new RemittanceDTO();
                    dto.setRemittanceId(rs.getLong("remittance_id"));
                    dto.setCustomerId(rs.getLong("customer_id"));
                    dto.setBeneficiaryId(rs.getLong("beneficiary_id"));
                    dto.setBeneficiaryName(rs.getString("beneficiary_name"));
                    dto.setCurrencyCode(rs.getString("currency_code"));
                    dto.setWithdrawalAccountId(rs.getLong("withdrawal_account_id"));
                    dto.setFxAmount(rs.getBigDecimal("fx_amount"));
                    dto.setAppliedRate(rs.getBigDecimal("applied_rate"));
                    dto.setKrwAmount(rs.getBigDecimal("krw_amount"));
                    dto.setSendFee(rs.getBigDecimal("send_fee"));
                    dto.setCableCharge(rs.getBigDecimal("cable_charge"));
                    dto.setPurposeCode(rs.getString("purpose_code"));
                    dto.setStatusCode(rs.getString("status_code"));
                    dto.setRequestedAt(rs.getTimestamp("requested_at"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("외화송금 내역 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
