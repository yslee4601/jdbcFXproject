package com.shinhan.fx.exchg.view;

import java.util.List;

import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.common.dto.BranchDTO;
import com.shinhan.fx.common.dto.CurrencyDTO;
import com.shinhan.fx.exchg.dto.ExchangeOrderDTO;

/** 환전 도메인 콘솔 출력/선택. */
public class ExchangeOrderView {

    /** 환전 신청 내역 출력. */
    public void printOrders(List<ExchangeOrderDTO> orders) {
        ConsoleUtil.title("환전 신청내역 조회");
        if (orders.isEmpty()) {
            System.out.println("  신청 내역이 없습니다.");
            ConsoleUtil.line();
            return;
        }
        System.out.printf("  %-6s %-19s %-6s %12s %12s %14s %-10s %-10s%n",
                "주문", "신청일시", "통화", "외화금액", "적용환율", "원화금액", "수령방법", "상태");
        ConsoleUtil.thinLine();
        for (ExchangeOrderDTO o : orders) {
            System.out.printf("  %-6d %-19s %-6s %12s %12s %14s %-10s %-10s%n",
                    o.getOrderId(),
                    o.getRequestedAt() == null ? "-" : o.getRequestedAt().toString().substring(0, 19),
                    o.getCurrencyCode(),
                    ConsoleUtil.money(o.getFxAmount()),
                    ConsoleUtil.rate(o.getAppliedRate()),
                    ConsoleUtil.money(o.getKrwAmount()),
                    methodLabel(o.getReceiveMethodCode()),
                    o.getStatusCode());
        }
        ConsoleUtil.line();
    }

    public String selectCurrency(List<CurrencyDTO> currencies) {
        System.out.println("  [통화 선택]");
        for (int i = 0; i < currencies.size(); i++) {
            CurrencyDTO c = currencies.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, c.getCurrencyCode(), c.getCurrencyName());
        }
        int sel = ConsoleUtil.readMenu("  선택: ", 1, currencies.size());
        return currencies.get(sel - 1).getCurrencyCode();
    }

    public AccountDTO selectKrwAccount(List<AccountDTO> accounts) {
        if (accounts.isEmpty()) {
            return null;
        }
        System.out.println("  [출금 원화계좌 선택]");
        for (AccountDTO a : accounts) {
            System.out.printf("  %d. %s 잔액 %s원%n",
                    a.getAccountId(), a.getAccountNo(), ConsoleUtil.money(a.getBalance()));
        }
        long id = ConsoleUtil.readInt("  계좌 번호: ");
        return accounts.stream().filter(a -> a.getAccountId() == id).findFirst().orElse(null);
    }

    public BranchDTO selectBranch(List<BranchDTO> branches) {
        if (branches.isEmpty()) {
            return null;
        }
        System.out.println("  [수령 영업점 선택]");
        for (int i = 0; i < branches.size(); i++) {
            BranchDTO b = branches.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, b.getBranchName(), b.getBranchCode());
        }
        int sel = ConsoleUtil.readMenu("  선택: ", 1, branches.size());
        return branches.get(sel - 1);
    }

    private String methodLabel(String code) {
        return switch (code) {
            case "BRANCH" -> "영업점";
            case "AIRPORT" -> "공항";
            case "FX_ACCOUNT" -> "외화계좌";
            default -> code;
        };
    }
}
