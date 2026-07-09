package com.shinhan.fx.remittance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.remittance.dto.BeneficiaryDTO;

/** FX_REMITTANCE_BENEFICIARY (수취인) DAO. */
public class BeneficiaryDAO {

    /** 수취인 등록 후 생성된 ID 반환. (단건 INSERT - 자체 커넥션) */
    public long insert(BeneficiaryDTO dto) {
        String sql = "INSERT INTO FX_REMITTANCE_BENEFICIARY "
                   + "(beneficiary_id, customer_id, country_code, bank_code, beneficiary_name, "
                   + " account_no, swift_code, address) "
                   + "VALUES (SEQ_BENEFICIARY.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[] {"beneficiary_id"})) {
            ps.setLong(1, dto.getCustomerId());
            ps.setString(2, dto.getCountryCode());
            if (dto.getBankCode() == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, dto.getBankCode());
            }
            ps.setString(4, dto.getBeneficiaryName());
            ps.setString(5, dto.getAccountNo());
            ps.setString(6, dto.getSwiftCode());
            ps.setString(7, dto.getAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("수취인 등록 실패: " + e.getMessage(), e);
        }
        throw new RuntimeException("수취인 ID 생성 실패");
    }

    /** 고객의 수취인 목록. */
    public List<BeneficiaryDTO> findByCustomer(long customerId) {
        String sql = "SELECT b.beneficiary_id, b.customer_id, b.country_code, co.country_name, "
                   + "b.bank_code, bk.bank_name, b.beneficiary_name, b.account_no, b.swift_code, b.address "
                   + "FROM FX_REMITTANCE_BENEFICIARY b "
                   + "JOIN COUNTRY co ON b.country_code = co.country_code "
                   + "LEFT JOIN BANK bk ON b.bank_code = bk.bank_code "
                   + "WHERE b.customer_id = ? ORDER BY b.beneficiary_id";
        List<BeneficiaryDTO> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BeneficiaryDTO dto = new BeneficiaryDTO();
                    dto.setBeneficiaryId(rs.getLong("beneficiary_id"));
                    dto.setCustomerId(rs.getLong("customer_id"));
                    dto.setCountryCode(rs.getString("country_code"));
                    dto.setCountryName(rs.getString("country_name"));
                    dto.setBankCode(rs.getString("bank_code"));
                    dto.setBankName(rs.getString("bank_name"));
                    dto.setBeneficiaryName(rs.getString("beneficiary_name"));
                    dto.setAccountNo(rs.getString("account_no"));
                    dto.setSwiftCode(rs.getString("swift_code"));
                    dto.setAddress(rs.getString("address"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("수취인 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }
}
