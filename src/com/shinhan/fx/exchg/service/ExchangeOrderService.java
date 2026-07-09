package com.shinhan.fx.exchg.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.FxCalc;
import com.shinhan.fx.common.dao.AccountDAO;
import com.shinhan.fx.common.dao.BranchDAO;
import com.shinhan.fx.common.dao.CurrencyDAO;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.common.dto.BranchDTO;
import com.shinhan.fx.common.dto.CurrencyDTO;
import com.shinhan.fx.exchg.dao.ExchangeOrderDAO;
import com.shinhan.fx.exchg.dao.ExgOrderStatusHistDAO;
import com.shinhan.fx.exchg.dto.ExchangeOrderDTO;
import com.shinhan.fx.exchange.dao.ExchangeRateDAO;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;

/**
 * 환전 도메인 비즈니스 로직.
 * 환전 신청 시 원화계좌(ACCOUNT) 출금 + 주문/상태이력 기록을 한 트랜잭션으로 처리한다.
 */
public class ExchangeOrderService {

    private final ExchangeOrderDAO orderDAO = new ExchangeOrderDAO();
    private final ExgOrderStatusHistDAO histDAO = new ExgOrderStatusHistDAO();
    private final ExchangeRateDAO rateDAO = new ExchangeRateDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final CurrencyDAO currencyDAO = new CurrencyDAO();
    private final BranchDAO branchDAO = new BranchDAO();

    public List<CurrencyDTO> getCurrencies() {
        return currencyDAO.findAll();
    }

    public List<BranchDTO> getBranches() {
        return branchDAO.findAll();
    }

    public List<AccountDTO> getKrwAccounts(long customerId) {
        return accountDAO.findByCustomer(customerId);
    }

    public List<ExchangeOrderDTO> getOrders(long customerId) {
        return orderDAO.findByCustomer(customerId);
    }

    /**
     * 인터넷 환전 신청. 적용환율: 현찰 사실 때(cash_buy).
     * @return 신청 결과 메시지
     */
    public String applyExchange(long customerId, String currencyCode, BigDecimal fxAmount,
                                long withdrawalAccountId, String receiveMethodCode,
                                String receiveBranchCode, Date receiveDate) {
        ExchangeRateDTO rate = rateDAO.findLatestRate(currencyCode);
        if (rate == null) {
            throw new AppException("적용 환율 정보가 없습니다: " + currencyCode);
        }
        BigDecimal appliedRate = FxCalc.nvl(rate.getCashBuy(), rate.getBaseRate());
        BigDecimal krwAmount = FxCalc.toKrw(fxAmount, appliedRate, rate.getUnit());

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            AccountDTO krwAcc = accountDAO.findById(con, withdrawalAccountId);
            if (krwAcc == null || krwAcc.getCustomerId() != customerId) {
                throw new AppException("출금계좌를 찾을 수 없습니다.");
            }
            if (krwAcc.getBalance().compareTo(krwAmount) < 0) {
                throw new AppException("원화 잔액이 부족합니다. 필요: " + krwAmount
                        + " 원, 보유: " + krwAcc.getBalance() + " 원");
            }

            // 1) 원화계좌 출금
            accountDAO.addBalance(con, withdrawalAccountId, krwAmount.negate());
            // 2) 환전 주문 등록
            ExchangeOrderDTO dto = new ExchangeOrderDTO();
            dto.setCustomerId(customerId);
            dto.setCurrencyCode(currencyCode);
            dto.setWithdrawalAccountId(withdrawalAccountId);
            dto.setReceiveBranchCode(receiveBranchCode);
            dto.setFxAmount(fxAmount);
            dto.setAppliedRate(appliedRate);
            dto.setKrwAmount(krwAmount);
            dto.setReceiveMethodCode(receiveMethodCode);
            dto.setReceiveDate(receiveDate);
            long orderId = orderDAO.insert(con, dto);
            // 3) 상태 이력
            histDAO.insert(con, orderId, "REQUESTED", "인터넷 환전 신청 접수");

            con.commit();
            return String.format("환전 신청 완료 (주문번호 %d): %s %s, 출금 %s원 (적용환율 %s)",
                    orderId, fxAmount.toPlainString(), currencyCode,
                    krwAmount.toPlainString(), appliedRate.toPlainString());
        } catch (AppException e) {
            DBConnection.rollback(con);
            throw e;
        } catch (SQLException e) {
            DBConnection.rollback(con);
            throw new AppException("환전 신청 중 오류로 거래가 취소되었습니다: " + e.getMessage(), e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ignore) {
                }
                DBConnection.close(con);
            }
        }
    }
}
