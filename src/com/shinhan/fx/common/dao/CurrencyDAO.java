package com.shinhan.fx.common.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.dto.CurrencyDTO;

/** CURRENCY 기준정보 DAO. */
public class CurrencyDAO {

    public List<CurrencyDTO> findAll() {
        String sql = "SELECT currency_code, currency_name, unit FROM CURRENCY ORDER BY currency_code";
        List<CurrencyDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("통화 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    private CurrencyDTO map(ResultSet rs) throws SQLException {
        CurrencyDTO dto = new CurrencyDTO();
        dto.setCurrencyCode(rs.getString("currency_code"));
        dto.setCurrencyName(rs.getString("currency_name"));
        dto.setUnit(rs.getInt("unit"));
        return dto;
    }
}
