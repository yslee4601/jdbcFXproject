package com.shinhan.fx.exchg.dto;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * FX_EXCHANGE_ORDER (인터넷 환전 신청) VO.
 * currencyName / branchName / accountNo 는 조인 결과(표시용).
 */
public class ExchangeOrderDTO {

    private long orderId;
    private long customerId;
    private String currencyCode;
    private String currencyName;
    private long withdrawalAccountId;
    private String withdrawalAccountNo;
    private String receiveBranchCode;
    private String branchName;
    private BigDecimal fxAmount;
    private BigDecimal appliedRate;
    private BigDecimal krwAmount;
    private String receiveMethodCode;   // BRANCH/AIRPORT/FX_ACCOUNT
    private Date receiveDate;
    private String statusCode;
    private Timestamp requestedAt;

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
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

    public long getWithdrawalAccountId() {
        return withdrawalAccountId;
    }

    public void setWithdrawalAccountId(long withdrawalAccountId) {
        this.withdrawalAccountId = withdrawalAccountId;
    }

    public String getWithdrawalAccountNo() {
        return withdrawalAccountNo;
    }

    public void setWithdrawalAccountNo(String withdrawalAccountNo) {
        this.withdrawalAccountNo = withdrawalAccountNo;
    }

    public String getReceiveBranchCode() {
        return receiveBranchCode;
    }

    public void setReceiveBranchCode(String receiveBranchCode) {
        this.receiveBranchCode = receiveBranchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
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

    public String getReceiveMethodCode() {
        return receiveMethodCode;
    }

    public void setReceiveMethodCode(String receiveMethodCode) {
        this.receiveMethodCode = receiveMethodCode;
    }

    public Date getReceiveDate() {
        return receiveDate;
    }

    public void setReceiveDate(Date receiveDate) {
        this.receiveDate = receiveDate;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public Timestamp getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(Timestamp requestedAt) {
        this.requestedAt = requestedAt;
    }
}
