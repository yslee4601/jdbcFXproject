package com.shinhan.fx.exchange.dto;

import java.math.BigDecimal;

/**
 * FX_EXCHANGE_RATE (회차별 통화 환율) VO.
 * currencyName 은 CURRENCY 조인 결과(표시용).
 */
public class ExchangeRateDTO {

    private long rateId;
    private long announceId;
    private String currencyCode;
    private String currencyName;
    private int unit;               // 환율 고시 단위 (USD=1, JPY=100)
    private BigDecimal baseRate;    // 매매기준율
    private BigDecimal cashBuy;     // 현찰 사실 때
    private BigDecimal cashSell;    // 현찰 파실 때
    private BigDecimal sendRate;    // 송금 보내실 때
    private BigDecimal receiveRate; // 송금 받으실 때

    public long getRateId() {
        return rateId;
    }

    public void setRateId(long rateId) {
        this.rateId = rateId;
    }

    public long getAnnounceId() {
        return announceId;
    }

    public void setAnnounceId(long announceId) {
        this.announceId = announceId;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public int getUnit() {
        return unit;
    }

    public void setUnit(int unit) {
        this.unit = unit;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(BigDecimal baseRate) {
        this.baseRate = baseRate;
    }

    public BigDecimal getCashBuy() {
        return cashBuy;
    }

    public void setCashBuy(BigDecimal cashBuy) {
        this.cashBuy = cashBuy;
    }

    public BigDecimal getCashSell() {
        return cashSell;
    }

    public void setCashSell(BigDecimal cashSell) {
        this.cashSell = cashSell;
    }

    public BigDecimal getSendRate() {
        return sendRate;
    }

    public void setSendRate(BigDecimal sendRate) {
        this.sendRate = sendRate;
    }

    public BigDecimal getReceiveRate() {
        return receiveRate;
    }

    public void setReceiveRate(BigDecimal receiveRate) {
        this.receiveRate = receiveRate;
    }
}
