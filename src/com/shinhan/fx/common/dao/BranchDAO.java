package com.shinhan.fx.common.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.dto.BranchDTO;

/** BRANCH 기준정보 DAO. */
public class BranchDAO {

    public List<BranchDTO> findAll() {
        String sql = "SELECT branch_code, branch_name FROM BRANCH ORDER BY branch_code";
        List<BranchDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BranchDTO dto = new BranchDTO();
                dto.setBranchCode(rs.getString("branch_code"));
                dto.setBranchName(rs.getString("branch_name"));
                list.add(dto);
            }
        } catch (SQLException e) {
            throw new RuntimeException("영업점 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
