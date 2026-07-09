package com.shinhan.fx.deposit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.shinhan.fx.deposit.dto.FxTradeDTO;

/** FX_TRADE (외화 매입/매도) DAO. */
public class FxTradeDAO {

    /**
     * 매매 거래 등록 (트랜잭션 커넥션 사용).
     * @return 생성된 trade_id (원장 ref_id 연결용)
     */
    public long insert(Connection con, FxTradeDTO dto) throws SQLException {
        String sql = "INSERT INTO FX_TRADE "
                   + "(trade_id, customer_id, fx_account_id, krw_account_id, currency_code, "
                   + " trade_type, rate_type, fx_amount, applied_rate, krw_amount, reservation_yn, status_code) "
                   + "VALUES (SEQ_FX_TRADE.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'N', 'DONE')";
        // Oracle: 생성된 PK 컬럼명을 지정해 getGeneratedKeys 로 회수
        try (PreparedStatement ps = con.prepareStatement(sql, new String[] {"trade_id"})) {
            ps.setLong(1, dto.getCustomerId());
            ps.setLong(2, dto.getFxAccountId());
            ps.setLong(3, dto.getKrwAccountId());
            ps.setString(4, dto.getCurrencyCode());
            ps.setString(5, dto.getTradeType());
            ps.setString(6, dto.getRateType());
            ps.setBigDecimal(7, dto.getFxAmount());
            ps.setBigDecimal(8, dto.getAppliedRate());
            ps.setBigDecimal(9, dto.getKrwAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("거래 ID 생성 실패");
    }
}
