package com.shinhan.fx.remittance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** FX_REMITTANCE_STATUS_HISTORY (송금 상태이력) DAO. */
public class RemitStatusHistDAO {

    /** 상태 이력 추가 (트랜잭션 커넥션 사용). */
    public int insert(Connection con, long remittanceId, String statusCode) throws SQLException {
        String sql = "INSERT INTO FX_REMITTANCE_STATUS_HISTORY "
                   + "(history_id, remittance_id, status_code) "
                   + "VALUES (SEQ_REMIT_HIST.NEXTVAL, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, remittanceId);
            ps.setString(2, statusCode);
            return ps.executeUpdate();
        }
    }
}
