package com.shinhan.fx.common.dto;

/** CURRENCY 테이블 매핑 VO. */
public class CurrencyDTO {

    private String currencyCode;
    private String currencyName;
    private int unit;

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
}
