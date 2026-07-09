package com.shinhan.fx.remittance.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.FxCalc;
import com.shinhan.fx.common.dao.AccountDAO;
import com.shinhan.fx.common.dao.BankDAO;
import com.shinhan.fx.common.dao.CountryDAO;
import com.shinhan.fx.common.dao.CurrencyDAO;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.common.dto.BankDTO;
import com.shinhan.fx.common.dto.CountryDTO;
import com.shinhan.fx.common.dto.CurrencyDTO;
import com.shinhan.fx.deposit.dao.FxAccountDAO;
import com.shinhan.fx.deposit.dao.FxAccountTxDAO;
import com.shinhan.fx.deposit.dto.FxAccountDTO;
import com.shinhan.fx.deposit.dto.FxAccountTxDTO;
import com.shinhan.fx.exchange.dao.ExchangeRateDAO;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;
import com.shinhan.fx.remittance.dao.BeneficiaryDAO;
import com.shinhan.fx.remittance.dao.IncomingRemittanceDAO;
import com.shinhan.fx.remittance.dao.RemitStatusHistDAO;
import com.shinhan.fx.remittance.dao.RemittanceDAO;
import com.shinhan.fx.remittance.dto.BeneficiaryDTO;
import com.shinhan.fx.remittance.dto.IncomingRemittanceDTO;
import com.shinhan.fx.remittance.dto.RemittanceDTO;

/**
 * 송금 도메인 비즈니스 로직.
 * - 해외송금: 원화계좌 출금(송금액+수수료) + 송금/상태이력 기록을 한 트랜잭션으로 처리.
 * - 받을송금 입금: 외화계좌 입금 + 외화원장(REMIT_IN) + 입금건 상태(CREDITED)를 한 트랜잭션으로 처리.
 */
public class RemittanceService {

    private final RemittanceDAO remittanceDAO = new RemittanceDAO();
    private final RemitStatusHistDAO histDAO = new RemitStatusHistDAO();
    private final BeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
    private final IncomingRemittanceDAO incomingDAO = new IncomingRemittanceDAO();
    private final ExchangeRateDAO rateDAO = new ExchangeRateDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final CurrencyDAO currencyDAO = new CurrencyDAO();
    private final CountryDAO countryDAO = new CountryDAO();
    private final BankDAO bankDAO = new BankDAO();
    // 받을송금 입금 시 외화계좌 원장 처리를 위해 외화예금 DAO 재사용
    private final FxAccountDAO fxAccountDAO = new FxAccountDAO();
    private final FxAccountTxDAO fxTxDAO = new FxAccountTxDAO();

    /* ===================== 기준정보/조회 ===================== */

    public List<CurrencyDTO> getCurrencies() {
        return currencyDAO.findAll();
    }

    public List<CountryDTO> getCountries() {
        return countryDAO.findAll();
    }

    public List<BankDTO> getBanks() {
        return bankDAO.findAll();
    }

    public List<AccountDTO> getKrwAccounts(long customerId) {
        return accountDAO.findByCustomer(customerId);
    }

    public List<BeneficiaryDTO> getBeneficiaries(long customerId) {
        return beneficiaryDAO.findByCustomer(customerId);
    }

    public List<RemittanceDTO> getRemittances(long customerId) {
        return remittanceDAO.findByCustomer(customerId);
    }

    public List<IncomingRemittanceDTO> getIncomingPending(long customerId) {
        return incomingDAO.findPendingByCustomer(customerId);
    }

    /** 수취인 신규 등록. @return beneficiaryId */
    public long registerBeneficiary(BeneficiaryDTO dto) {
        if (dto.getBeneficiaryName() == null || dto.getBeneficiaryName().isBlank()) {
            throw new AppException("수취인명을 입력하세요.");
        }
        if (dto.getAccountNo() == null || dto.getAccountNo().isBlank()) {
            throw new AppException("수취인 계좌번호를 입력하세요.");
        }
        return beneficiaryDAO.insert(dto);
    }

    /* ===================== 해외송금 ===================== */

    /**
     * 해외송금 신청. 적용환율: 송금 보낼 때(send_rate).
     * 출금액 = 원화환산액 + 송금수수료 + 전신료.
     */
    public String sendRemittance(long customerId, long beneficiaryId, String currencyCode,
                                 BigDecimal fxAmount, long withdrawalAccountId,
                                 BigDecimal sendFee, BigDecimal cableCharge, String purposeCode) {
        ExchangeRateDTO rate = rateDAO.findLatestRate(currencyCode);
        if (rate == null) {
            throw new AppException("적용 환율 정보가 없습니다: " + currencyCode);
        }
        BigDecimal appliedRate = FxCalc.nvl(rate.getSendRate(), rate.getBaseRate());
        BigDecimal krwAmount = FxCalc.toKrw(fxAmount, appliedRate, rate.getUnit());
        BigDecimal totalWithdraw = krwAmount.add(sendFee).add(cableCharge);

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            AccountDTO krwAcc = accountDAO.findById(con, withdrawalAccountId);
            if (krwAcc == null || krwAcc.getCustomerId() != customerId) {
                throw new AppException("출금계좌를 찾을 수 없습니다.");
            }
            if (krwAcc.getBalance().compareTo(totalWithdraw) < 0) {
                throw new AppException("원화 잔액이 부족합니다. 필요(송금액+수수료): "
                        + totalWithdraw + " 원, 보유: " + krwAcc.getBalance() + " 원");
            }

            // 1) 원화계좌 출금 (송금액 + 수수료)
            accountDAO.addBalance(con, withdrawalAccountId, totalWithdraw.negate());
            // 2) 송금 등록
            RemittanceDTO dto = new RemittanceDTO();
            dto.setCustomerId(customerId);
            dto.setBeneficiaryId(beneficiaryId);
            dto.setCurrencyCode(currencyCode);
            dto.setWithdrawalAccountId(withdrawalAccountId);
            dto.setFxAmount(fxAmount);
            dto.setAppliedRate(appliedRate);
            dto.setKrwAmount(krwAmount);
            dto.setSendFee(sendFee);
            dto.setCableCharge(cableCharge);
            dto.setPurposeCode(purposeCode);
            long remittanceId = remittanceDAO.insert(con, dto);
            // 3) 상태 이력
            histDAO.insert(con, remittanceId, "REQUESTED");

            con.commit();
            return String.format("해외송금 신청 완료 (송금번호 %d): %s %s, 총 출금 %s원 "
                            + "(원화환산 %s + 수수료 %s)",
                    remittanceId, fxAmount.toPlainString(), currencyCode,
                    totalWithdraw.toPlainString(), krwAmount.toPlainString(),
                    sendFee.add(cableCharge).toPlainString());
        } catch (AppException e) {
            DBConnection.rollback(con);
            throw e;
        } catch (SQLException e) {
            DBConnection.rollback(con);
            throw new AppException("송금 신청 중 오류로 거래가 취소되었습니다: " + e.getMessage(), e);
        } finally {
            restoreAndClose(con);
        }
    }

    /* ===================== 받을 외화송금 입금 ===================== */

    /** 받을송금(PENDING) 1건을 외화계좌에 입금 처리. */
    public String creditIncoming(long customerId, long incomingId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            IncomingRemittanceDTO inc = incomingDAO.findById(con, incomingId);
            if (inc == null || inc.getCustomerId() != customerId) {
                throw new AppException("받을송금 건을 찾을 수 없습니다.");
            }
            if (!"PENDING".equals(inc.getStatusCode())) {
                throw new AppException("이미 입금 처리된 건입니다.");
            }
            FxAccountDTO fxAcc = fxAccountDAO.findById(con, inc.getFxAccountId());
            if (fxAcc == null) {
                throw new AppException("입금할 외화계좌를 찾을 수 없습니다.");
            }

            // 1) 외화계좌 입금
            fxAccountDAO.addBalance(con, inc.getFxAccountId(), inc.getFxAmount());
            BigDecimal balanceAfter = fxAcc.getBalance().add(inc.getFxAmount());
            // 2) 외화원장 기록 (REMIT_IN)
            FxAccountTxDTO tx = new FxAccountTxDTO();
            tx.setFxAccountId(inc.getFxAccountId());
            tx.setTxTypeCode("REMIT_IN");
            tx.setFxAmount(inc.getFxAmount());
            tx.setBalanceAfter(balanceAfter);
            tx.setRefType("REMIT");
            tx.setRefId(inc.getIncomingId());
            tx.setDescription("받을 외화송금 입금 - " + safe(inc.getSenderName()));
            fxTxDAO.insert(con, tx);
            // 3) 입금건 상태 변경
            incomingDAO.updateStatus(con, incomingId, "CREDITED");

            con.commit();
            return String.format("입금 완료: %s %s → 외화계좌 %s (입금 후 잔액 %s)",
                    inc.getFxAmount().toPlainString(), inc.getCurrencyCode(),
                    inc.getFxAccountNo(), balanceAfter.toPlainString());
        } catch (AppException e) {
            DBConnection.rollback(con);
            throw e;
        } catch (SQLException e) {
            DBConnection.rollback(con);
            throw new AppException("입금 처리 중 오류로 거래가 취소되었습니다: " + e.getMessage(), e);
        } finally {
            restoreAndClose(con);
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void restoreAndClose(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignore) {
            }
            DBConnection.close(con);
        }
    }
}
