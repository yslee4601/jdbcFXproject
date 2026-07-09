package com.shinhan.fx.exchange.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;
import com.shinhan.fx.exchange.dto.RatePointDTO;

/**
 * FX_EXCHANGE_RATE (회차별 통화 환율) DAO.
 * findLatestRate 는 환전/송금/외화예금 도메인에서도 재사용한다(적용환율 스냅샷용).
 */
public class ExchangeRateDAO {

    private static final String SELECT_COLS =
            "r.rate_id, r.announce_id, r.currency_code, c.currency_name, c.unit, "
          + "r.base_rate, r.cash_buy, r.cash_sell, r.send_rate, r.receive_rate ";

    /** 특정 고시회차의 통화별 환율 목록 (통화코드순). */
    public List<ExchangeRateDTO> findByAnnounce(long announceId) {
        String sql = "SELECT " + SELECT_COLS
                   + "FROM FX_EXCHANGE_RATE r "
                   + "JOIN CURRENCY c ON r.currency_code = c.currency_code "
                   + "WHERE r.announce_id = ? "
                   + "ORDER BY r.currency_code";
        List<ExchangeRateDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, announceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("회차별 환율 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    /** 통화의 가장 최근 환율 1건 (다른 도메인의 적용환율 산정에 사용). 없으면 null. */
    public ExchangeRateDTO findLatestRate(String currencyCode) {
        String sql = "SELECT * FROM ("
                   + "  SELECT " + SELECT_COLS
                   + "  FROM FX_EXCHANGE_RATE r "
                   + "  JOIN CURRENCY c ON r.currency_code = c.currency_code "
                   + "  JOIN FX_RATE_ANNOUNCEMENT a ON r.announce_id = a.announce_id "
                   + "  WHERE r.currency_code = ? "
                   + "  ORDER BY a.announce_date DESC, a.round_no DESC) "
                   + "WHERE ROWNUM = 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, currencyCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("최신 환율 조회 실패: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * 통화의 일자별 매매기준율 추이 (같은 날은 최신 회차 1점). 기간별 변동 그래프용.
     * ROW_NUMBER 분석함수로 announce_date 마다 최신 round_no 1건만 남긴다.
     */
    public List<RatePointDTO> findRateHistoryByCurrency(String currencyCode) {
        String sql = "SELECT announce_date, round_no, base_rate FROM ("
                   + "  SELECT a.announce_date, a.round_no, r.base_rate, "
                   + "         ROW_NUMBER() OVER (PARTITION BY a.announce_date ORDER BY a.round_no DESC) rn "
                   + "  FROM FX_EXCHANGE_RATE r "
                   + "  JOIN FX_RATE_ANNOUNCEMENT a ON r.announce_id = a.announce_id "
                   + "  WHERE r.currency_code = ?) "
                   + "WHERE rn = 1 ORDER BY announce_date";
        List<RatePointDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, currencyCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RatePointDTO p = new RatePointDTO();
                    p.setAnnounceDate(rs.getDate("announce_date"));
                    p.setRoundNo(rs.getInt("round_no"));
                    p.setBaseRate(rs.getBigDecimal("base_rate"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("환율 추이 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    private ExchangeRateDTO map(ResultSet rs) throws SQLException {
        ExchangeRateDTO dto = new ExchangeRateDTO();
        dto.setRateId(rs.getLong("rate_id"));
        dto.setAnnounceId(rs.getLong("announce_id"));
        dto.setCurrencyCode(rs.getString("currency_code"));
        dto.setCurrencyName(rs.getString("currency_name"));
        dto.setUnit(rs.getInt("unit"));
        dto.setBaseRate(rs.getBigDecimal("base_rate"));
        dto.setCashBuy(rs.getBigDecimal("cash_buy"));
        dto.setCashSell(rs.getBigDecimal("cash_sell"));
        dto.setSendRate(rs.getBigDecimal("send_rate"));
        dto.setReceiveRate(rs.getBigDecimal("receive_rate"));
        return dto;
    }
}
