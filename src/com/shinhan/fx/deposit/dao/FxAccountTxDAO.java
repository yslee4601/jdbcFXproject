package com.shinhan.fx.deposit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.deposit.dto.FxAccountTxDTO;

/** FX_ACCOUNT_TRANSACTION (외화계좌 거래원장, append-only) DAO. */
public class FxAccountTxDAO {

    /** 거래 기록 추가 (트랜잭션 커넥션 사용). */
    public int insert(Connection con, FxAccountTxDTO dto) throws SQLException {
        String sql = "INSERT INTO FX_ACCOUNT_TRANSACTION "
                   + "(tx_id, fx_account_id, tx_type_code, fx_amount, balance_after, "
                   + " applied_rate, krw_amount, ref_type, ref_id, description) "
                   + "VALUES (SEQ_FX_TX.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, dto.getFxAccountId());
            ps.setString(2, dto.getTxTypeCode());
            ps.setBigDecimal(3, dto.getFxAmount());
            ps.setBigDecimal(4, dto.getBalanceAfter());
            ps.setBigDecimal(5, dto.getAppliedRate());
            ps.setBigDecimal(6, dto.getKrwAmount());
            ps.setString(7, dto.getRefType());
            if (dto.getRefId() == null) {
                ps.setNull(8, Types.NUMERIC);
            } else {
                ps.setLong(8, dto.getRefId());
            }
            ps.setString(9, dto.getDescription());
            return ps.executeUpdate();
        }
    }

    /** 외화계좌의 거래명세 (최신순). */
    public List<FxAccountTxDTO> findByAccount(long fxAccountId) {
        String sql = "SELECT tx_id, fx_account_id, tx_type_code, fx_amount, balance_after, "
                   + "applied_rate, krw_amount, ref_type, ref_id, tx_at, description "
                   + "FROM FX_ACCOUNT_TRANSACTION WHERE fx_account_id = ? "
                   + "ORDER BY tx_at DESC, tx_id DESC";
        List<FxAccountTxDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, fxAccountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FxAccountTxDTO dto = new FxAccountTxDTO();
                    dto.setTxId(rs.getLong("tx_id"));
                    dto.setFxAccountId(rs.getLong("fx_account_id"));
                    dto.setTxTypeCode(rs.getString("tx_type_code"));
                    dto.setFxAmount(rs.getBigDecimal("fx_amount"));
                    dto.setBalanceAfter(rs.getBigDecimal("balance_after"));
                    dto.setAppliedRate(rs.getBigDecimal("applied_rate"));
                    dto.setKrwAmount(rs.getBigDecimal("krw_amount"));
                    dto.setRefType(rs.getString("ref_type"));
                    long refId = rs.getLong("ref_id");
                    dto.setRefId(rs.wasNull() ? null : refId);
                    dto.setTxAt(rs.getTimestamp("tx_at"));
                    dto.setDescription(rs.getString("description"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("거래명세 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
