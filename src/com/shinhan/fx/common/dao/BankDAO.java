package com.shinhan.fx.common.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.dto.BankDTO;

/** BANK 기준정보 DAO. */
public class BankDAO {

    public List<BankDTO> findAll() {
        String sql = "SELECT bank_code, bank_name, swift_code FROM BANK ORDER BY bank_code";
        List<BankDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BankDTO dto = new BankDTO();
                dto.setBankCode(rs.getString("bank_code"));
                dto.setBankName(rs.getString("bank_name"));
                dto.setSwiftCode(rs.getString("swift_code"));
                list.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException("은행 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
