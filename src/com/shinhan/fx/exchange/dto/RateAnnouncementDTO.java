package com.shinhan.fx.exchange.dto;

import java.sql.Date;

/** FX_RATE_ANNOUNCEMENT (환율 고시 회차 헤더) VO. */
public class RateAnnouncementDTO {

    private long announceId;
    private Date announceDate;
    private int roundNo;
    private String announceTime;

    public long getAnnounceId() {
        return announceId;
    }

    public void setAnnounceId(long announceId) {
        this.announceId = announceId;
    }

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

    public String getAnnounceTime() {
        return announceTime;
    }

    public void setAnnounceTime(String announceTime) {
        this.announceTime = announceTime;
    }
}
