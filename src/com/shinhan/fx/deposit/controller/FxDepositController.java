package com.shinhan.fx.deposit.controller;

import java.math.BigDecimal;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.Session;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.deposit.dto.FxAccountDTO;
import com.shinhan.fx.deposit.service.FxDepositService;
import com.shinhan.fx.deposit.view.FxDepositView;

/** 외화예금 메뉴 흐름 제어. */
public class FxDepositController {

    private final FxDepositService service = new FxDepositService();
    private final FxDepositView view = new FxDepositView();

    public void start() {
        while (true) {
            ConsoleUtil.title("[외환] 외화예금");
            System.out.println("  1. 외화예금 조회");
            System.out.println("  2. 외화예금 거래명세");
            System.out.println("  3. 외화 매입 (현재환율)");
            System.out.println("  4. 외화 매도 (현재환율)");
            System.out.println("  5. 외화예금 해지");
            System.out.println("  0. 이전 메뉴");
            int sel = ConsoleUtil.readMenu("  선택: ", 0, 5);
            try {
                switch (sel) {
                    case 1 -> view.printAccounts(accounts());
                    case 2 -> showTransactions();
                    case 3 -> buy();
                    case 4 -> sell();
                    case 5 -> close();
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

    private List<FxAccountDTO> accounts() {
        return service.getAccounts(Session.getCustomerId());
    }

    private void showTransactions() {
        ConsoleUtil.title("외화예금 거래명세");
        FxAccountDTO acc = view.selectAccount(accounts(), "  계좌 선택(번호): ");
        if (acc == null) {
            throw new AppException("선택한 계좌가 없습니다.");
        }
        view.printTransactions(acc, service.getTransactions(acc.getFxAccountId()));
    }

    private void buy() {
        ConsoleUtil.title("외화 매입 (현재환율)");
        FxAccountDTO fxAcc = view.selectAccount(accounts(), "  입금할 외화계좌 선택(번호): ");
        if (fxAcc == null) {
            throw new AppException("선택한 외화계좌가 없습니다.");
        }
        AccountDTO krwAcc = view.selectKrwAccount(
                service.getKrwAccounts(Session.getCustomerId()), "  출금할 원화계좌 선택(번호): ");
        if (krwAcc == null) {
            throw new AppException("선택한 원화계좌가 없습니다.");
        }
        BigDecimal fxAmount = ConsoleUtil.readAmount("  매입할 외화 금액(" + fxAcc.getCurrencyCode() + "): ");
        if (!ConsoleUtil.confirm("  매입을 진행할까요?")) {
            System.out.println("  취소했습니다.");
            return;
        }
        String result = service.buy(Session.getCustomerId(), fxAcc.getFxAccountId(),
                krwAcc.getAccountId(), fxAmount);
        System.out.println("\n  [완료] " + result);
    }

    private void sell() {
        ConsoleUtil.title("외화 매도 (현재환율)");
        FxAccountDTO fxAcc = view.selectAccount(accounts(), "  출금할 외화계좌 선택(번호): ");
        if (fxAcc == null) {
            throw new AppException("선택한 외화계좌가 없습니다.");
        }
        AccountDTO krwAcc = view.selectKrwAccount(
                service.getKrwAccounts(Session.getCustomerId()), "  입금받을 원화계좌 선택(번호): ");
        if (krwAcc == null) {
            throw new AppException("선택한 원화계좌가 없습니다.");
        }
        BigDecimal fxAmount = ConsoleUtil.readAmount("  매도할 외화 금액(" + fxAcc.getCurrencyCode() + "): ");
        if (!ConsoleUtil.confirm("  매도를 진행할까요?")) {
            System.out.println("  취소했습니다.");
            return;
        }
        String result = service.sell(Session.getCustomerId(), fxAcc.getFxAccountId(),
                krwAcc.getAccountId(), fxAmount);
        System.out.println("\n  [완료] " + result);
    }

    private void close() {
        ConsoleUtil.title("외화예금 해지");
        FxAccountDTO fxAcc = view.selectAccount(accounts(), "  해지할 외화계좌 선택(번호): ");
        if (fxAcc == null) {
            throw new AppException("선택한 외화계좌가 없습니다.");
        }
        AccountDTO krwAcc = view.selectKrwAccount(
                service.getKrwAccounts(Session.getCustomerId()), "  정산금 입금받을 원화계좌 선택(번호): ");
        if (krwAcc == null) {
            throw new AppException("선택한 원화계좌가 없습니다.");
        }
        System.out.println("  현재 잔액 " + ConsoleUtil.money(fxAcc.getBalance())
                + " " + fxAcc.getCurrencyCode() + " 을(를) 원화로 정산 후 해지합니다.");
        if (!ConsoleUtil.confirm("  해지를 진행할까요?")) {
            System.out.println("  취소했습니다.");
            return;
        }
        String result = service.close(Session.getCustomerId(), fxAcc.getFxAccountId(),
                krwAcc.getAccountId());
        System.out.println("\n  [완료] " + result);
    }
}
