package com.shinhan.fx.exchange.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.exchange.dto.RateAlertDTO;

/** FX_RATE_ALERT (지정환율 SMS 통지) DAO. */
public class RateAlertDAO {

    /** 알림 신청 등록. */
    public int insert(RateAlertDTO dto) {
        String sql = "INSERT INTO FX_RATE_ALERT "
                   + "(alert_id, customer_id, currency_code, rate_type, target_rate, direction, active_yn) "
                   + "VALUES (SEQ_RATE_ALERT.NEXTVAL, ?, ?, ?, ?, ?, 'Y')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, dto.getCustomerId());
            ps.setString(2, dto.getCurrencyCode());
            ps.setString(3, dto.getRateType());
            ps.setBigDecimal(4, dto.getTargetRate());
            ps.setString(5, dto.getDirection());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("지정환율 알림 등록 실패: " + e.getMessage(), e);
        }
    }

    /** 고객의 알림 신청 목록. */
    public List<RateAlertDTO> findByCustomer(long customerId) {
        String sql = "SELECT alert_id, customer_id, currency_code, rate_type, target_rate, "
                   + "direction, active_yn, created_at "
                   + "FROM FX_RATE_ALERT WHERE customer_id = ? ORDER BY alert_id DESC";
        List<RateAlertDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RateAlertDTO dto = new RateAlertDTO();
                    dto.setAlertId(rs.getLong("alert_id"));
                    dto.setCustomerId(rs.getLong("customer_id"));
                    dto.setCurrencyCode(rs.getString("currency_code"));
                    dto.setRateType(rs.getString("rate_type"));
                    dto.setTargetRate(rs.getBigDecimal("target_rate"));
                    dto.setDirection(rs.getString("direction"));
                    dto.setActiveYn(rs.getString("active_yn"));
                    dto.setCreatedAt(rs.getDate("created_at"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("지정환율 알림 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
