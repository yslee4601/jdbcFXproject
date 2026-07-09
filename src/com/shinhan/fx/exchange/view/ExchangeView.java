package com.shinhan.fx.exchange.view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.FileExportUtil;
import com.shinhan.fx.exchange.dto.ExchangeRateDTO;
import com.shinhan.fx.exchange.dto.RateAlertDTO;
import com.shinhan.fx.exchange.dto.RateAnnouncementDTO;
import com.shinhan.fx.exchange.dto.RatePointDTO;

/** 환율 도메인 콘솔 출력/입력. */
public class ExchangeView {

    /** 국제환율 고시표 출력. */
    public void printBoard(RateAnnouncementDTO ann, List<ExchangeRateDTO> rates) {
        if (ann == null) {
            System.out.println("\n  고시된 환율 정보가 없습니다. (시드 데이터를 확인하세요)");
            return;
        }
        ConsoleUtil.title("국제환율 고시표");
        System.out.printf("  고시일자: %s   %d회차   고시시각: %s%n",
                ann.getAnnounceDate(), ann.getRoundNo(),
                ann.getAnnounceTime() == null ? "-" : ann.getAnnounceTime());
        ConsoleUtil.thinLine();
        System.out.printf("  %-5s %-10s %12s %12s %12s %12s %12s%n",
                "통화", "통화명", "매매기준율", "현찰사실때", "현찰파실때", "송금보낼때", "송금받을때");
        ConsoleUtil.thinLine();
        for (ExchangeRateDTO r : rates) {
            System.out.printf("  %-5s %-10s %12s %12s %12s %12s %12s%n",
                    r.getCurrencyCode(),
                    r.getCurrencyName(),
                    ConsoleUtil.rate(r.getBaseRate()),
                    ConsoleUtil.rate(r.getCashBuy()),
                    ConsoleUtil.rate(r.getCashSell()),
                    ConsoleUtil.rate(r.getSendRate()),
                    ConsoleUtil.rate(r.getReceiveRate()));
        }
        ConsoleUtil.line();
    }

    /**
     * 고시표를 CSV 파일로 저장 (할 일 #8).
     * @return 저장 경로
     */
    public String saveBoardToFile(RateAnnouncementDTO ann, List<ExchangeRateDTO> rates) {
        String header = "통화,통화명,매매기준율,현찰사실때,현찰파실때,송금보낼때,송금받을때";
        List<String> rows = new ArrayList<>();
        for (ExchangeRateDTO r : rates) {
            rows.add(String.join(",",
                    r.getCurrencyCode(),
                    r.getCurrencyName(),
                    str(r.getBaseRate()),
                    str(r.getCashBuy()),
                    str(r.getCashSell()),
                    str(r.getSendRate()),
                    str(r.getReceiveRate())));
        }
        String fileName = String.format("고시표_%s_R%02d.csv",
                ann.getAnnounceDate().toString().replace("-", ""), ann.getRoundNo());
        return FileExportUtil.writeCsv(fileName, header, rows);
    }

    /** 저장된 CSV 목록 출력 후 선택받아 내용 출력. */
    public void readBoardFromFile() {
        List<String> files = FileExportUtil.listExports();
        if (files.isEmpty()) {
            System.out.println("\n  저장된 고시표 파일이 없습니다. 먼저 '고시표 파일 저장'을 실행하세요.");
            System.out.println("  (저장 위치: " + FileExportUtil.exportDir() + ")");
            return;
        }
        ConsoleUtil.title("저장된 고시표 파일 읽기");
        for (int i = 0; i < files.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, files.get(i));
        }
        int sel = ConsoleUtil.readMenu("  읽을 파일 번호: ", 1, files.size());
        String path = FileExportUtil.exportDir() + java.io.File.separator + files.get(sel - 1);
        ConsoleUtil.thinLine();
        for (String line : FileExportUtil.readLines(path)) {
            System.out.println("  " + line);
        }
        ConsoleUtil.line();
    }

    /**
     * 기간별(일자별) 매매기준율 변동 그래프 - ASCII 가로 막대.
     * 막대 길이는 최솟값~최댓값 사이에서 비례 스케일링한다(차이를 시각적으로 강조).
     */
    public void printRateGraph(String currencyCode, List<RatePointDTO> points) {
        ConsoleUtil.title("기간별 변동 그래프 - " + currencyCode + " 매매기준율(일자별)");
        if (points.isEmpty()) {
            System.out.println("  표시할 환율 추이 데이터가 없습니다. (시드 데이터를 확인하세요)");
            ConsoleUtil.line();
            return;
        }
        if (points.size() == 1) {
            RatePointDTO only = points.get(0);
            System.out.printf("  %s : %s  (데이터가 1건뿐이라 추이를 그릴 수 없습니다)%n",
                    only.getAnnounceDate(), ConsoleUtil.rate(only.getBaseRate()));
            ConsoleUtil.line();
            return;
        }

        BigDecimal min = points.get(0).getBaseRate();
        BigDecimal max = points.get(0).getBaseRate();
        for (RatePointDTO p : points) {
            if (p.getBaseRate().compareTo(min) < 0) {
                min = p.getBaseRate();
            }
            if (p.getBaseRate().compareTo(max) > 0) {
                max = p.getBaseRate();
            }
        }
        final int maxWidth = 40;
        final int minWidth = 2;
        double range = max.subtract(min).doubleValue();

        for (RatePointDTO p : points) {
            int barLen;
            if (range == 0.0) {
                barLen = maxWidth;
            } else {
                double ratio = p.getBaseRate().subtract(min).doubleValue() / range;
                barLen = minWidth + (int) Math.round(ratio * (maxWidth - minWidth));
            }
            String label = p.getAnnounceDate().toString().substring(5); // MM-dd
            System.out.printf("  %s |%s %s%n", label, "█".repeat(barLen),
                    ConsoleUtil.rate(p.getBaseRate()));
        }
        ConsoleUtil.thinLine();

        // 시작 -> 끝 등락
        BigDecimal first = points.get(0).getBaseRate();
        BigDecimal last = points.get(points.size() - 1).getBaseRate();
        BigDecimal diff = last.subtract(first);
        String arrow = diff.signum() > 0 ? "▲ 상승" : diff.signum() < 0 ? "▼ 하락" : "= 보합";
        System.out.printf("  기간: %s ~ %s   최저 %s / 최고 %s%n",
                points.get(0).getAnnounceDate(), points.get(points.size() - 1).getAnnounceDate(),
                ConsoleUtil.rate(min), ConsoleUtil.rate(max));
        System.out.printf("  처음 %s → 마지막 %s : %s (%s원)%n",
                ConsoleUtil.rate(first), ConsoleUtil.rate(last), arrow,
                ConsoleUtil.rate(diff.abs()));
        System.out.println("  ※ 막대가 길수록 1단위(예: 1달러)가 더 비쌈 = 그만큼 원화 가치가 낮음");
        ConsoleUtil.line();
    }

    /** 지정환율 알림 목록 출력. */
    public void printAlerts(List<RateAlertDTO> alerts) {
        ConsoleUtil.title("지정환율 SMS 통지 신청 내역");
        if (alerts.isEmpty()) {
            System.out.println("  신청 내역이 없습니다.");
            ConsoleUtil.line();
            return;
        }
        System.out.printf("  %-6s %-6s %-8s %14s %-8s %-6s%n",
                "번호", "통화", "기준", "목표환율", "조건", "활성");
        ConsoleUtil.thinLine();
        for (RateAlertDTO a : alerts) {
            System.out.printf("  %-6d %-6s %-8s %14s %-8s %-6s%n",
                    a.getAlertId(), a.getCurrencyCode(), a.getRateType(),
                    ConsoleUtil.rate(a.getTargetRate()),
                    "GTE".equals(a.getDirection()) ? "이상" : "이하",
                    a.getActiveYn());
        }
        ConsoleUtil.line();
    }

    private String str(java.math.BigDecimal v) {
        return v == null ? "" : v.toPlainString();
    }
}
