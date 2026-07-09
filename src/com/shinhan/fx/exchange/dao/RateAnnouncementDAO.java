package com.shinhan.fx.exchange.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.exchange.dto.RateAnnouncementDTO;

/** FX_RATE_ANNOUNCEMENT (고시 회차 헤더) DAO. */
public class RateAnnouncementDAO {

    /** 가장 최근 고시 회차 (최신 일자, 최신 회차). 없으면 null. */
    public RateAnnouncementDTO findLatest() {
        String sql = "SELECT * FROM ("
                   + "  SELECT announce_id, announce_date, round_no, announce_time "
                   + "  FROM FX_RATE_ANNOUNCEMENT "
                   + "  ORDER BY announce_date DESC, round_no DESC) "
                   + "WHERE ROWNUM = 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("최신 고시회차 조회 실패: " + e.getMessage(), e);
        }
        return null;
    }

    /** 특정 일자의 최신 회차. 없으면 null. */
    public RateAnnouncementDTO findByDate(Date date) {
        String sql = "SELECT * FROM ("
                   + "  SELECT announce_id, announce_date, round_no, announce_time "
                   + "  FROM FX_RATE_ANNOUNCEMENT "
                   + "  WHERE TRUNC(announce_date) = TRUNC(?) "
                   + "  ORDER BY round_no DESC) "
                   + "WHERE ROWNUM = 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("일자별 고시회차 조회 실패: " + e.getMessage(), e);
        }
        return null;
    }

    private RateAnnouncementDTO map(ResultSet rs) throws SQLException {
        RateAnnouncementDTO dto = new RateAnnouncementDTO();
        dto.setAnnounceId(rs.getLong("announce_id"));
        dto.setAnnounceDate(rs.getDate("announce_date"));
        dto.setRoundNo(rs.getInt("round_no"));
        dto.setAnnounceTime(rs.getString("announce_time"));
        return dto;
    }
}
