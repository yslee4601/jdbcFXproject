package com.shinhan.fx.remittance.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** FX_REMITTANCE (해외송금) VO. beneficiaryName 은 조인 결과(표시용). */
public class RemittanceDTO {

    private long remittanceId;
    private long customerId;
    private long beneficiaryId;
    private String beneficiaryName;
    private String currencyCode;
    private long withdrawalAccountId;
    private BigDecimal fxAmount;
    private BigDecimal appliedRate;
    private BigDecimal krwAmount;
    private BigDecimal sendFee;
    private BigDecimal cableCharge;
    private String purposeCode;
    private String statusCode;
    private Timestamp requestedAt;

    public long getRemittanceId() {
        return remittanceId;
    }

    public void setRemittanceId(long remittanceId) {
        this.remittanceId = remittanceId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(long beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public long getWithdrawalAccountId() {
        return withdrawalAccountId;
    }

    public void setWithdrawalAccountId(long withdrawalAccountId) {
        this.withdrawalAccountId = withdrawalAccountId;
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

    public BigDecimal getSendFee() {
        return sendFee;
    }

    public void setSendFee(BigDecimal sendFee) {
        this.sendFee = sendFee;
    }

    public BigDecimal getCableCharge() {
        return cableCharge;
    }

    public void setCableCharge(BigDecimal cableCharge) {
        this.cableCharge = cableCharge;
    }

    public String getPurposeCode() {
        return purposeCode;
    }

    public void setPurposeCode(String purposeCode) {
        this.purposeCode = purposeCode;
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
