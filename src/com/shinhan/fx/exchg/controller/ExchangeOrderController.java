package com.shinhan.fx.exchg.controller;

import java.math.BigDecimal;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.Session;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.common.dto.BranchDTO;
import com.shinhan.fx.exchg.service.ExchangeOrderService;
import com.shinhan.fx.exchg.view.ExchangeOrderView;

/** 환전 메뉴 흐름 제어. */
public class ExchangeOrderController {

    private final ExchangeOrderService service = new ExchangeOrderService();
    private final ExchangeOrderView view = new ExchangeOrderView();

    public void start() {
        while (true) {
            ConsoleUtil.title("[외환] 환전");
            System.out.println("  1. 인터넷 환전 신청");
            System.out.println("  2. 환전 신청내역 조회");
            System.out.println("  0. 이전 메뉴");
            int sel = ConsoleUtil.readMenu("  선택: ", 0, 2);
            try {
                switch (sel) {
                    case 1 -> apply();
                    case 2 -> view.printOrders(service.getOrders(Session.getCustomerId()));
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

    private void apply() {
        ConsoleUtil.title("인터넷 환전 신청");
        long customerId = Session.getCustomerId();

        String currency = view.selectCurrency(service.getCurrencies());
        BigDecimal fxAmount = ConsoleUtil.readAmount("  환전 금액(" + currency + "): ");

        AccountDTO krwAcc = view.selectKrwAccount(service.getKrwAccounts(customerId));
        if (krwAcc == null) {
            throw new AppException("출금할 원화계좌가 없습니다.");
        }

        System.out.println("  [수령 방법] 1. 영업점  2. 공항  3. 외화계좌");
        int m = ConsoleUtil.readMenu("  선택: ", 1, 3);
        String method = switch (m) {
            case 2 -> "AIRPORT";
            case 3 -> "FX_ACCOUNT";
            default -> "BRANCH";
        };

        String branchCode = null;
        if (method.equals("BRANCH") || method.equals("AIRPORT")) {
            BranchDTO branch = view.selectBranch(service.getBranches());
            if (branch == null) {
                throw new AppException("수령 영업점이 없습니다.");
            }
            branchCode = branch.getBranchCode();
        }

        if (!ConsoleUtil.confirm("  환전을 신청할까요?")) {
            System.out.println("  취소했습니다.");
            return;
        }
        String result = service.applyExchange(customerId, currency, fxAmount,
                krwAcc.getAccountId(), method, branchCode, null);
        System.out.println("\n  [완료] " + result);
    }
}
