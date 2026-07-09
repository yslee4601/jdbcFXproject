package com.shinhan.fx.deposit.dto;

import java.math.BigDecimal;

/** FX_TRADE (외화 매입/매도 거래) VO. */
public class FxTradeDTO {

    private long tradeId;
    private long customerId;
    private long fxAccountId;
    private long krwAccountId;
    private String currencyCode;
    private String tradeType;    // BUY/SELL
    private String rateType;     // NOW/FIXED
    private BigDecimal fxAmount;
    private BigDecimal appliedRate;
    private BigDecimal krwAmount;
    private String statusCode;

    public long getTradeId() {
        return tradeId;
    }

    public void setTradeId(long tradeId) {
        this.tradeId = tradeId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getFxAccountId() {
        return fxAccountId;
    }

    public void setFxAccountId(long fxAccountId) {
        this.fxAccountId = fxAccountId;
    }

    public long getKrwAccountId() {
        return krwAccountId;
    }

    public void setKrwAccountId(long krwAccountId) {
        this.krwAccountId = krwAccountId;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }

    public String getRateType() {
        return rateType;
    }

    public void setRateType(String rateType) {
        this.rateType = rateType;
    }

    public BigDecimal getFxAmount() {
        return fxAmount;
    }

    public void setFxAmount(BigDecimal fxAmount) {
        this.fxAmount = fxAmount;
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

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }
}
