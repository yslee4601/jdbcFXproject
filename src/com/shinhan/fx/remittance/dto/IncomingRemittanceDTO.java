package com.shinhan.fx.remittance.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** FX_INCOMING_REMITTANCE (받을 외화송금/입금) VO. fxAccountNo 는 조인 결과(표시용). */
public class IncomingRemittanceDTO {

    private long incomingId;
    private long customerId;
    private long fxAccountId;
    private String fxAccountNo;
    private String currencyCode;
    private BigDecimal fxAmount;
    private String senderName;
    private String senderBank;
    private String statusCode;
    private Timestamp receivedAt;

    public long getIncomingId() {
        return incomingId;
    }

    public void setIncomingId(long incomingId) {
        this.incomingId = incomingId;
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

    public String getFxAccountNo() {
        return fxAccountNo;
    }

    public void setFxAccountNo(String fxAccountNo) {
        this.fxAccountNo = fxAccountNo;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getFxAmount() {
        return fxAmount;
    }

    public void setFxAmount(BigDecimal fxAmount) {
        this.fxAmount = fxAmount;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderBank() {
        return senderBank;
    }

    public void setSenderBank(String senderBank) {
        this.senderBank = senderBank;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public Timestamp getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Timestamp receivedAt) {
        this.receivedAt = receivedAt;
    }
}
