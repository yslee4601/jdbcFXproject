package com.shinhan.fx.deposit.dto;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * FX_ACCOUNT (외화계좌) VO.
 * productName / currencyName 은 조인 결과(표시용).
 */
public class FxAccountDTO {

    private long fxAccountId;
    private long customerId;
    private long productId;
    private String currencyCode;
    private String currencyName;
    private String productName;
    private String accountNo;
    private BigDecimal balance;
    private String statusCode;
    private Date openedAt;
    private Date maturityDate;

    public long getFxAccountId() {
        return fxAccountId;
    }

    public void setFxAccountId(long fxAccountId) {
        this.fxAccountId = fxAccountId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getProductId() {
        return productId;
    }

    public void setProductId(long productId) {
        this.productId = productId;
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

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public Date getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(Date openedAt) {
        this.openedAt = openedAt;
    }

    public Date getMaturityDate() {
        return maturityDate;
    }

    public void setMaturityDate(Date maturityDate) {
        this.maturityDate = maturityDate;
    }
}
