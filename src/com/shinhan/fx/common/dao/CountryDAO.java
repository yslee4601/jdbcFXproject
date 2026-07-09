package com.shinhan.fx.common.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.dto.CountryDTO;

/** COUNTRY 기준정보 DAO. */
public class CountryDAO {

    public List<CountryDTO> findAll() {
        String sql = "SELECT country_code, country_name FROM COUNTRY ORDER BY country_code";
        List<CountryDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CountryDTO dto = new CountryDTO();
                dto.setCountryCode(rs.getString("country_code"));
                dto.setCountryName(rs.getString("country_name"));
                list.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException("국가 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
