package com.shinhan.fx.deposit.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.FxCalc;
import com.shinhan.fx.common.dao.AccountDAO;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.deposit.dao.FxAccountDAO;
import com.shinhan.fx.deposit.dao.FxAccountTxDAO;
import com.shinhan.fx.deposit.dao.FxTradeDAO;
import com.shinhan.fx.deposit.dto.FxAccountDTO;
import com.shinhan.fx.deposit.dto.FxAccountTxDTO;
import com.shinhan.fx.deposit.dto.FxTradeDTO;
import com.shinhan.fx.exchange.dao.ExchangeRateDAO;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;

/**
 * 외화예금 도메인 비즈니스 로직.
 *
 * 매입/매도/해지는 원화계좌(ACCOUNT)와 외화계좌(FX_ACCOUNT)를 동시에 변경하므로
 * 하나의 트랜잭션으로 묶어 ACID 를 보장한다(commit/rollback). 순수 JDBC 로
 * Spring 의 @Transactional 없이 직접 트랜잭션 경계를 관리하는 것이 이 프로젝트의 핵심.
 */
public class FxDepositService {

    private final FxAccountDAO fxAccountDAO = new FxAccountDAO();
    private final FxAccountTxDAO fxTxDAO = new FxAccountTxDAO();
    private final FxTradeDAO fxTradeDAO = new FxTradeDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final ExchangeRateDAO rateDAO = new ExchangeRateDAO();

    /* ===================== 조회 ===================== */

    public List<FxAccountDTO> getAccounts(long customerId) {
        return fxAccountDAO.findByCustomer(customerId);
    }

    public List<FxAccountTxDTO> getTransactions(long fxAccountId) {
        return fxTxDAO.findByAccount(fxAccountId);
    }

    /** 출금/입금에 쓸 원화계좌 목록. */
    public List<AccountDTO> getKrwAccounts(long customerId) {
        return accountDAO.findByCustomer(customerId);
    }

    /* ===================== 매입 (BUY) ===================== */

    /**
     * 외화 매입: 원화 출금 → 외화 입금.
     * 적용환율: 송금 보낼 때(send_rate, 전신환 매도율). 원화금액 = 외화 * 환율 / 고시단위.
     * @return 체결 결과 메시지
     */
    public String buy(long customerId, long fxAccountId, long krwAccountId, BigDecimal fxAmount) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            FxAccountDTO fxAcc = requireOwnedFxAccount(con, fxAccountId, customerId);
            AccountDTO krwAcc = requireOwnedKrwAccount(con, krwAccountId, customerId);

            ExchangeRateDTO rate = requireRate(fxAcc.getCurrencyCode());
            BigDecimal appliedRate = FxCalc.nvl(rate.getSendRate(), rate.getBaseRate());
            BigDecimal krwAmount = FxCalc.toKrw(fxAmount, appliedRate, rate.getUnit());

            if (krwAcc.getBalance().compareTo(krwAmount) < 0) {
                throw new AppException("원화 잔액이 부족합니다. 필요: " + krwAmount
                        + " 원, 보유: " + krwAcc.getBalance() + " 원");
            }

            // 1) 원화계좌 출금
            accountDAO.addBalance(con, krwAccountId, krwAmount.negate());
            // 2) 외화계좌 입금
            fxAccountDAO.addBalance(con, fxAccountId, fxAmount);
            BigDecimal balanceAfter = fxAcc.getBalance().add(fxAmount);
            // 3) 거래(FX_TRADE) 기록 → trade_id
            long tradeId = fxTradeDAO.insert(con,
                    buildTrade(customerId, fxAccountId, krwAccountId, fxAcc.getCurrencyCode(),
                            "BUY", fxAmount, appliedRate, krwAmount));
            // 4) 외화원장 기록
            fxTxDAO.insert(con, buildTx(fxAccountId, "BUY", fxAmount, balanceAfter,
                    appliedRate, krwAmount, tradeId, "외화 매입(현재환율)"));

            con.commit();
            return String.format("매입 완료: %s %s 입금 (적용환율 %s, 출금 %s원)",
                    fxAmount.toPlainString(), fxAcc.getCurrencyCode(),
                    appliedRate.toPlainString(), krwAmount.toPlainString());
        } catch (AppException e) {
            DBConnection.rollback(con);
            throw e;
        } catch (SQLException e) {
            DBConnection.rollback(con);
            throw new AppException("매입 처리 중 오류로 거래가 취소되었습니다: " + e.getMessage(), e);
        } finally {
            restoreAndClose(con);
        }
    }

    /* ===================== 매도 (SELL) ===================== */

    /**
     * 외화 매도: 외화 출금 → 원화 입금.
     * 적용환율: 송금 받을 때(receive_rate, 전신환 매입율).
     */
    public String sell(long customerId, long fxAccountId, long krwAccountId, BigDecimal fxAmount) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            FxAccountDTO fxAcc = requireOwnedFxAccount(con, fxAccountId, customerId);
            requireOwnedKrwAccount(con, krwAccountId, customerId);

            if (fxAcc.getBalance().compareTo(fxAmount) < 0) {
                throw new AppException("외화 잔액이 부족합니다. 보유: "
                        + fxAcc.getBalance() + " " + fxAcc.getCurrencyCode());
            }

            ExchangeRateDTO rate = requireRate(fxAcc.getCurrencyCode());
            BigDecimal appliedRate = FxCalc.nvl(rate.getReceiveRate(), rate.getBaseRate());
            BigDecimal krwAmount = FxCalc.toKrw(fxAmount, appliedRate, rate.getUnit());

            // 1) 외화계좌 출금
            fxAccountDAO.addBalance(con, fxAccountId, fxAmount.negate());
            BigDecimal balanceAfter = fxAcc.getBalance().subtract(fxAmount);
            // 2) 원화계좌 입금
            accountDAO.addBalance(con, krwAccountId, krwAmount);
            // 3) 거래 기록
            long tradeId = fxTradeDAO.insert(con,
                    buildTrade(customerId, fxAccountId, krwAccountId, fxAcc.getCurrencyCode(),
                            "SELL", fxAmount, appliedRate, krwAmount));
            // 4) 외화원장 기록
            fxTxDAO.insert(con, buildTx(fxAccountId, "SELL", fxAmount, balanceAfter,
                    appliedRate, krwAmount, tradeId, "외화 매도(현재환율)"));

            con.commit();
            return String.format("매도 완료: %s %s 출금 (적용환율 %s, 입금 %s원)",
                    fxAmount.toPlainString(), fxAcc.getCurrencyCode(),
                    appliedRate.toPlainString(), krwAmount.toPlainString());
        } catch (AppException e) {
            DBConnection.rollback(con);
            throw e;
        } catch (SQLException e) {
            DBConnection.rollback(con);
            throw new AppException("매도 처리 중 오류로 거래가 취소되었습니다: " + e.getMessage(), e);
        } finally {
            restoreAndClose(con);
        }
    }

    /* ===================== 해지 (CLOSE) ===================== */

    /**
     * 외화예금 해지: 잔액 전액을 매도(원화 정산)하고 계좌를 CLOSED 로 변경.
     */
    public String close(long customerId, long fxAccountId, long krwAccountId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            FxAccountDTO fxAcc = requireOwnedFxAccount(con, fxAccountId, customerId);
            requireOwnedKrwAccount(con, krwAccountId, customerId);
            if ("CLOSED".equals(fxAcc.getStatusCode())) {
                throw new AppException("이미 해지된 계좌입니다.");
            }

            BigDecimal remain = fxAcc.getBalance();
            ExchangeRateDTO rate = requireRate(fxAcc.getCurrencyCode());
            BigDecimal appliedRate = FxCalc.nvl(rate.getReceiveRate(), rate.getBaseRate());
            BigDecimal krwAmount = FxCalc.toKrw(remain, appliedRate, rate.getUnit());

            if (remain.signum() > 0) {
                // 잔액 전액 출금 → 원화 정산 입금
                fxAccountDAO.addBalance(con, fxAccountId, remain.negate());
                accountDAO.addBalance(con, krwAccountId, krwAmount);
                fxTxDAO.insert(con, buildTx(fxAccountId, "CLOSE", remain, BigDecimal.ZERO,
                        appliedRate, krwAmount, null, "외화예금 해지 정산"));
            }
            fxAccountDAO.updateStatus(con, fxAccountId, "CLOSED");

            con.commit();
            return String.format("해지 완료: 잔액 %s %s → %s원 정산 입금",
                    remain.toPlainString(), fxAcc.getCurrencyCode(), krwAmount.toPlainString());
        } catch (AppException e) {
            DBConnection.rollback(con);
            throw e;
        } catch (SQLException e) {
            DBConnection.rollback(con);
            throw new AppException("해지 처리 중 오류로 거래가 취소되었습니다: " + e.getMessage(), e);
        } finally {
            restoreAndClose(con);
        }
    }

    /* ===================== 내부 헬퍼 ===================== */

    private FxAccountDTO requireOwnedFxAccount(Connection con, long fxAccountId, long customerId)
            throws SQLException {
        FxAccountDTO acc = fxAccountDAO.findById(con, fxAccountId);
        if (acc == null || acc.getCustomerId() != customerId) {
            throw new AppException("외화계좌를 찾을 수 없습니다.");
        }
        return acc;
    }

    private AccountDTO requireOwnedKrwAccount(Connection con, long accountId, long customerId)
            throws SQLException {
        AccountDTO acc = accountDAO.findById(con, accountId);
        if (acc == null || acc.getCustomerId() != customerId) {
            throw new AppException("원화계좌를 찾을 수 없습니다.");
        }
        return acc;
    }

    private ExchangeRateDTO requireRate(String currencyCode) {
        ExchangeRateDTO rate = rateDAO.findLatestRate(currencyCode);
        if (rate == null) {
            throw new AppException("적용 환율 정보가 없습니다: " + currencyCode);
        }
        return rate;
    }

    private FxTradeDTO buildTrade(long customerId, long fxAccountId, long krwAccountId,
                                  String currencyCode, String tradeType,
                                  BigDecimal fxAmount, BigDecimal appliedRate, BigDecimal krwAmount) {
        FxTradeDTO t = new FxTradeDTO();
        t.setCustomerId(customerId);
        t.setFxAccountId(fxAccountId);
        t.setKrwAccountId(krwAccountId);
        t.setCurrencyCode(currencyCode);
        t.setTradeType(tradeType);
        t.setRateType("NOW");
        t.setFxAmount(fxAmount);
        t.setAppliedRate(appliedRate);
        t.setKrwAmount(krwAmount);
        return t;
    }

    private FxAccountTxDTO buildTx(long fxAccountId, String txType, BigDecimal fxAmount,
                                   BigDecimal balanceAfter, BigDecimal appliedRate,
                                   BigDecimal krwAmount, Long tradeId, String desc) {
        FxAccountTxDTO tx = new FxAccountTxDTO();
        tx.setFxAccountId(fxAccountId);
        tx.setTxTypeCode(txType);
        tx.setFxAmount(fxAmount);
        tx.setBalanceAfter(balanceAfter);
        tx.setAppliedRate(appliedRate);
        tx.setKrwAmount(krwAmount);
        tx.setRefType(tradeId == null ? null : "TRADE");
        tx.setRefId(tradeId);
        tx.setDescription(desc);
        return tx;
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
