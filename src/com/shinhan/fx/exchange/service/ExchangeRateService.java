package com.shinhan.fx.exchange.service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.dao.CurrencyDAO;
import com.shinhan.fx.common.dto.CurrencyDTO;
import com.shinhan.fx.exchange.dao.ExchangeRateDAO;
import com.shinhan.fx.exchange.dao.RateAlertDAO;
import com.shinhan.fx.exchange.dao.RateAnnouncementDAO;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;
import com.shinhan.fx.exchange.dto.RateAlertDTO;
import com.shinhan.fx.exchange.dto.RateAnnouncementDTO;
import com.shinhan.fx.exchange.dto.RatePointDTO;

/** 환율 도메인 비즈니스 로직. */
public class ExchangeRateService {

    private final RateAnnouncementDAO announcementDAO = new RateAnnouncementDAO();
    private final ExchangeRateDAO rateDAO = new ExchangeRateDAO();
    private final RateAlertDAO alertDAO = new RateAlertDAO();
    private final CurrencyDAO currencyDAO = new CurrencyDAO();

    /** 최신 고시 회차. */
    public RateAnnouncementDTO getLatestAnnouncement() {
        return announcementDAO.findLatest();
    }

    /** 특정 일자의 고시 회차. */
    public RateAnnouncementDTO getAnnouncementByDate(Date date) {
        return announcementDAO.findByDate(date);
    }

    /** 회차의 통화별 환율 목록. */
    public List<ExchangeRateDTO> getRates(long announceId) {
        return rateDAO.findByAnnounce(announceId);
    }

    /** 통화 목록 (선택용). */
    public List<CurrencyDTO> getCurrencies() {
        return currencyDAO.findAll();
    }

    /** 통화의 일자별 매매기준율 추이 (기간별 변동 그래프용). */
    public List<RatePointDTO> getRateHistory(String currencyCode) {
        return rateDAO.findRateHistoryByCurrency(currencyCode);
    }

    /** 지정환율 SMS 통지 신청. */
    public void registerAlert(long customerId, String currencyCode, String rateType,
                              BigDecimal targetRate, String direction) {
        if (!"GTE".equals(direction) && !"LTE".equals(direction)) {
            throw new AppException("조건은 GTE(이상) 또는 LTE(이하)만 가능합니다.");
        }
        RateAlertDTO dto = new RateAlertDTO();
        dto.setCustomerId(customerId);
        dto.setCurrencyCode(currencyCode);
        dto.setRateType(rateType);
        dto.setTargetRate(targetRate);
        dto.setDirection(direction);
        alertDAO.insert(dto);
    }

    /** 고객의 지정환율 알림 목록. */
    public List<RateAlertDTO> getAlerts(long customerId) {
        return alertDAO.findByCustomer(customerId);
    }
}
