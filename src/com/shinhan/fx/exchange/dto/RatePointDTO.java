package com.shinhan.fx.exchange.dto;

import java.math.BigDecimal;
import java.sql.Date;

/** 기간별 변동 그래프의 한 점 (일자 + 회차 + 매매기준율). */
public class RatePointDTO {

    private Date announceDate;
    private int roundNo;
    private BigDecimal baseRate;

    public Date getAnnounceDate() {
        return announceDate;
    }

    public void setAnnounceDate(Date announceDate) {
        this.announceDate = announceDate;
    }

    public int getRoundNo() {
        return roundNo;
    }

    public void setRoundNo(int roundNo) {
        this.roundNo = roundNo;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(BigDecimal baseRate) {
        this.baseRate = baseRate;
    }
}
