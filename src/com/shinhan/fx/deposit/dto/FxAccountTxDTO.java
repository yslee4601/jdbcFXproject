package com.shinhan.fx.deposit.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** FX_ACCOUNT_TRANSACTION (외화계좌 거래원장) VO. */
public class FxAccountTxDTO {

    private long txId;
    private long fxAccountId;
    private String txTypeCode;   // DEPOSIT/WITHDRAW/INTEREST/BUY/SELL/REMIT_IN/CLOSE
    private BigDecimal fxAmount;
    private BigDecimal balanceAfter;
    private BigDecimal appliedRate;
    private BigDecimal krwAmount;
    private String refType;      // ORDER/TRADE/REMIT
    private Long refId;
    private Timestamp txAt;
    private String description;

    public long getTxId() {
        return txId;
    }

    public void setTxId(long txId) {
        this.txId = txId;
    }

    public long getFxAccountId() {
        return fxAccountId;
    }

    public void setFxAccountId(long fxAccountId) {
        this.fxAccountId = fxAccountId;
    }

    public String getTxTypeCode() {
        return txTypeCode;
    }

    public void setTxTypeCode(String txTypeCode) {
        this.txTypeCode = txTypeCode;
    }

    public BigDecimal getFxAmount() {
        return fxAmount;
    }

    public void setFxAmount(BigDecimal fxAmount) {
        this.fxAmount = fxAmount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public BigDecimal getAppliedRate() {
        return appliedRate;
    }

    public void setAppliedRate(BigDecimal appliedRate) {
        this.appliedRate = appliedRate;
    }

    public BigDecimal getKrwAmount() {
        return krwAmount;
    }

    public void setKrwAmount(BigDecimal krwAmount) {
        this.krwAmount = krwAmount;
    }

    public String getRefType() {
        return refType;
    }

    public void setRefType(String refType) {
        this.refType = refType;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public Timestamp getTxAt() {
        return txAt;
    }

    public void setTxAt(Timestamp txAt) {
        this.txAt = txAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
