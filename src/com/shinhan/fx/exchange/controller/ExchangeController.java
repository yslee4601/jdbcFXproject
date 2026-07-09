package com.shinhan.fx.exchange.controller;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.Session;
import com.shinhan.fx.common.dto.CurrencyDTO;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;
import com.shinhan.fx.exchange.dto.RateAnnouncementDTO;
import com.shinhan.fx.exchange.service.ExchangeRateService;
import com.shinhan.fx.exchange.view.ExchangeView;

/** 환율 메뉴 흐름 제어. */
public class ExchangeController {

    private final ExchangeRateService service = new ExchangeRateService();
    private final ExchangeView view = new ExchangeView();

    public void start() {
        while (true) {
            ConsoleUtil.title("[외환] 환율");
            System.out.println("  1. 국제환율 고시표 조회");
            System.out.println("  2. 일자별 조회");
            System.out.println("  3. 고시표 파일 저장 (CSV)");
            System.out.println("  4. 저장된 고시표 파일 읽기");
            System.out.println("  5. 지정환율 SMS 통지 신청");
            System.out.println("  6. 지정환율 신청내역 조회");
            System.out.println("  7. 기간별 변동 그래프");
            System.out.println("  0. 이전 메뉴");
            int sel = ConsoleUtil.readMenu("  선택: ", 0, 7);
            try {
                switch (sel) {
                    case 1 -> showLatestBoard();
                    case 2 -> showBoardByDate();
                    case 3 -> saveBoard();
                    case 4 -> view.readBoardFromFile();
                    case 5 -> registerAlert();
                    case 6 -> view.printAlerts(service.getAlerts(Session.getCustomerId()));
                    case 7 -> showRateGraph();
                    case 0 -> { return; }
                }
            } catch (AppException e) {
                System.out.println("\n  [안내] " + e.getMessage());
            }
            if (sel != 0) {
                ConsoleUtil.pause();
            }
        }
    }

    private void showLatestBoard() {
        RateAnnouncementDTO ann = service.getLatestAnnouncement();
        if (ann == null) {
            view.printBoard(null, List.of());
            return;
        }
        view.printBoard(ann, service.getRates(ann.getAnnounceId()));
    }

    private void showBoardByDate() {
        String input = ConsoleUtil.readLine("  조회 일자 (YYYY-MM-DD): ");
        Date date;
        try {
            date = Date.valueOf(input);
        } catch (IllegalArgumentException e) {
            throw new AppException("날짜 형식이 올바르지 않습니다. 예: 2026-06-17");
        }
        RateAnnouncementDTO ann = service.getAnnouncementByDate(date);
        if (ann == null) {
            System.out.println("\n  해당 일자의 고시 정보가 없습니다.");
            return;
        }
        view.printBoard(ann, service.getRates(ann.getAnnounceId()));
    }

    private void saveBoard() {
        RateAnnouncementDTO ann = service.getLatestAnnouncement();
        if (ann == null) {
            System.out.println("\n  저장할 고시표가 없습니다.");
            return;
        }
        List<ExchangeRateDTO> rates = service.getRates(ann.getAnnounceId());
        String path = view.saveBoardToFile(ann, rates);
        System.out.println("\n  [저장 완료] " + path);
    }

    private void showRateGraph() {
        ConsoleUtil.title("기간별 변동 그래프");
        String currency = selectCurrency();
        view.printRateGraph(currency, service.getRateHistory(currency));
    }

    private void registerAlert() {
        ConsoleUtil.title("지정환율 SMS 통지 신청");
        String currency = selectCurrency();
        if (currency == null) {
            return;
        }
        System.out.println("  기준: 1. 매매기준율(BASE)  2. 송금보낼때(SEND)  3. 송금받을때(RECEIVE)");
        int t = ConsoleUtil.readMenu("  선택: ", 1, 3);
        String rateType = switch (t) {
            case 2 -> "SEND";
            case 3 -> "RECEIVE";
            default -> "BASE";
        };
        BigDecimal target = ConsoleUtil.readAmount("  목표 환율: ");
        System.out.println("  조건: 1. 목표 이상(GTE)  2. 목표 이하(LTE)");
        int d = ConsoleUtil.readMenu("  선택: ", 1, 2);
        String direction = (d == 1) ? "GTE" : "LTE";

        service.registerAlert(Session.getCustomerId(), currency, rateType, target, direction);
        System.out.println("\n  [신청 완료] " + currency + " " + ConsoleUtil.rate(target)
                + " " + ("GTE".equals(direction) ? "이상" : "이하")
                + " 도달 시 SMS로 통지합니다. (모의)");
    }

    /** 통화 목록을 보여주고 선택받아 통화코드 반환. 취소 시 null. */
    private String selectCurrency() {
        List<CurrencyDTO> currencies = service.getCurrencies();
        for (int i = 0; i < currencies.size(); i++) {
            CurrencyDTO c = currencies.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, c.getCurrencyCode(), c.getCurrencyName());
        }
        int sel = ConsoleUtil.readMenu("  통화 선택: ", 1, currencies.size());
        return currencies.get(sel - 1).getCurrencyCode();
    }
}
