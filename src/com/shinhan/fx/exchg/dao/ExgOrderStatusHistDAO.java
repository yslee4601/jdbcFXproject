package com.shinhan.fx.exchg.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** FX_EXG_ORDER_STATUS_HIST (환전 주문 상태이력) DAO. */
public class ExgOrderStatusHistDAO {

    /** 상태 이력 추가 (트랜잭션 커넥션 사용). */
    public int insert(Connection con, long orderId, String statusCode, String memo) throws SQLException {
        String sql = "INSERT INTO FX_EXG_ORDER_STATUS_HIST "
                   + "(history_id, order_id, status_code, memo) "
                   + "VALUES (SEQ_EXG_HIST.NEXTVAL, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setString(2, statusCode);
            ps.setString(3, memo);
            return ps.executeUpdate();
        }
    }
}
