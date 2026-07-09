package com.shinhan.fx.deposit.view;

import java.util.List;

import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.deposit.dto.FxAccountDTO;
import com.shinhan.fx.deposit.dto.FxAccountTxDTO;

/** 외화예금 도메인 콘솔 출력/선택. */
public class FxDepositView {

    /** 외화계좌 목록 출력. */
    public void printAccounts(List<FxAccountDTO> accounts) {
        ConsoleUtil.title("외화예금 조회");
        if (accounts.isEmpty()) {
            System.out.println("  보유한 외화계좌가 없습니다.");
            ConsoleUtil.line();
            return;
        }
        System.out.printf("  %-4s %-18s %-6s %-12s %15s %-8s%n",
                "번호", "계좌번호", "통화", "상품", "잔액", "상태");
        ConsoleUtil.thinLine();
        for (FxAccountDTO a : accounts) {
            System.out.printf("  %-4d %-18s %-6s %-12s %15s %-8s%n",
                    a.getFxAccountId(), a.getAccountNo(), a.getCurrencyCode(),
                    a.getProductName(), ConsoleUtil.money(a.getBalance()), a.getStatusCode());
        }
        ConsoleUtil.line();
    }

    /** 거래명세 출력. */
    public void printTransactions(FxAccountDTO acc, List<FxAccountTxDTO> txs) {
        ConsoleUtil.title("외화예금 거래명세 - " + acc.getAccountNo() + " (" + acc.getCurrencyCode() + ")");
        if (txs.isEmpty()) {
            System.out.println("  거래 내역이 없습니다.");
            ConsoleUtil.line();
            return;
        }
        System.out.printf("  %-19s %-9s %14s %14s %12s %14s%n",
                "거래일시", "구분", "거래금액", "거래후잔액", "적용환율", "원화금액");
        ConsoleUtil.thinLine();
        for (FxAccountTxDTO t : txs) {
            System.out.printf("  %-19s %-9s %14s %14s %12s %14s%n",
                    t.getTxAt() == null ? "-" : t.getTxAt().toString().substring(0, 19),
                    txTypeLabel(t.getTxTypeCode()),
                    ConsoleUtil.money(t.getFxAmount()),
                    ConsoleUtil.money(t.getBalanceAfter()),
                    ConsoleUtil.rate(t.getAppliedRate()),
                    ConsoleUtil.money(t.getKrwAmount()));
        }
        ConsoleUtil.line();
    }

    /** 외화계좌를 번호로 선택. 없거나 취소 시 null. */
    public FxAccountDTO selectAccount(List<FxAccountDTO> accounts, String prompt) {
        if (accounts.isEmpty()) {
            System.out.println("  보유한 외화계좌가 없습니다.");
            return null;
        }
        for (FxAccountDTO a : accounts) {
            System.out.printf("  %d. %s [%s] 잔액 %s %s (%s)%n",
                    a.getFxAccountId(), a.getAccountNo(), a.getCurrencyCode(),
                    ConsoleUtil.money(a.getBalance()), a.getCurrencyCode(), a.getStatusCode());
        }
        long id = ConsoleUtil.readInt(prompt);
        return accounts.stream().filter(a -> a.getFxAccountId() == id).findFirst().orElse(null);
    }

    /** 원화계좌 선택. 없거나 취소 시 null. */
    public AccountDTO selectKrwAccount(List<AccountDTO> accounts, String prompt) {
        if (accounts.isEmpty()) {
            System.out.println("  원화 결제계좌가 없습니다.");
            return null;
        }
        for (AccountDTO a : accounts) {
            System.out.printf("  %d. %s 잔액 %s원%n",
                    a.getAccountId(), a.getAccountNo(), ConsoleUtil.money(a.getBalance()));
        }
        long id = ConsoleUtil.readInt(prompt);
        return accounts.stream().filter(a -> a.getAccountId() == id).findFirst().orElse(null);
    }

    private String txTypeLabel(String code) {
        return switch (code) {
            case "BUY" -> "매입";
            case "SELL" -> "매도";
            case "DEPOSIT" -> "입금";
            case "WITHDRAW" -> "출금";
            case "INTEREST" -> "이자";
            case "REMIT_IN" -> "송금입금";
            case "CLOSE" -> "해지";
            default -> code;
        };
    }
}
