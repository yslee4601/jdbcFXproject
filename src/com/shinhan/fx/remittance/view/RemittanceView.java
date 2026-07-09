package com.shinhan.fx.remittance.view;

import java.util.List;

import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.common.dto.BankDTO;
import com.shinhan.fx.common.dto.CountryDTO;
import com.shinhan.fx.common.dto.CurrencyDTO;
import com.shinhan.fx.remittance.dto.BeneficiaryDTO;
import com.shinhan.fx.remittance.dto.IncomingRemittanceDTO;
import com.shinhan.fx.remittance.dto.RemittanceDTO;

/** 송금 도메인 콘솔 출력/선택. */
public class RemittanceView {

    /** 외화송금 내역 출력. */
    public void printRemittances(List<RemittanceDTO> list) {
        ConsoleUtil.title("외화송금 내역조회");
        if (list.isEmpty()) {
            System.out.println("  송금 내역이 없습니다.");
            ConsoleUtil.line();
            return;
        }
        System.out.printf("  %-6s %-19s %-12s %-6s %12s %14s %-10s%n",
                "번호", "신청일시", "수취인", "통화", "송금액", "원화금액", "상태");
        ConsoleUtil.thinLine();
        for (RemittanceDTO r : list) {
            System.out.printf("  %-6d %-19s %-12s %-6s %12s %14s %-10s%n",
                    r.getRemittanceId(),
                    r.getRequestedAt() == null ? "-" : r.getRequestedAt().toString().substring(0, 19),
                    r.getBeneficiaryName(), r.getCurrencyCode(),
                    ConsoleUtil.money(r.getFxAmount()), ConsoleUtil.money(r.getKrwAmount()),
                    r.getStatusCode());
        }
        ConsoleUtil.line();
    }

    /** 받을송금(PENDING) 목록 출력. */
    public void printIncoming(List<IncomingRemittanceDTO> list) {
        ConsoleUtil.title("받을 외화송금 (입금대기)");
        if (list.isEmpty()) {
            System.out.println("  입금 대기중인 받을송금이 없습니다.");
            ConsoleUtil.line();
            return;
        }
        System.out.printf("  %-6s %-18s %-6s %14s %-14s %-14s%n",
                "번호", "입금 외화계좌", "통화", "금액", "송금인", "송금은행");
        ConsoleUtil.thinLine();
        for (IncomingRemittanceDTO i : list) {
            System.out.printf("  %-6d %-18s %-6s %14s %-14s %-14s%n",
                    i.getIncomingId(), i.getFxAccountNo(), i.getCurrencyCode(),
                    ConsoleUtil.money(i.getFxAmount()),
                    i.getSenderName() == null ? "-" : i.getSenderName(),
                    i.getSenderBank() == null ? "-" : i.getSenderBank());
        }
        ConsoleUtil.line();
    }

    public void printBeneficiaries(List<BeneficiaryDTO> list) {
        for (BeneficiaryDTO b : list) {
            System.out.printf("  %d. %s / %s / %s%s%n",
                    b.getBeneficiaryId(), b.getBeneficiaryName(), b.getCountryName(),
                    b.getAccountNo(),
                    b.getSwiftCode() == null ? "" : " (SWIFT " + b.getSwiftCode() + ")");
        }
    }

    public String selectCurrency(List<CurrencyDTO> currencies) {
        System.out.println("  [송금 통화 선택]");
        for (int i = 0; i < currencies.size(); i++) {
            CurrencyDTO c = currencies.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, c.getCurrencyCode(), c.getCurrencyName());
        }
        int sel = ConsoleUtil.readMenu("  선택: ", 1, currencies.size());
        return currencies.get(sel - 1).getCurrencyCode();
    }

    public CountryDTO selectCountry(List<CountryDTO> countries) {
        System.out.println("  [수취 국가 선택]");
        for (int i = 0; i < countries.size(); i++) {
            CountryDTO c = countries.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, c.getCountryName(), c.getCountryCode());
        }
        int sel = ConsoleUtil.readMenu("  선택: ", 1, countries.size());
        return countries.get(sel - 1);
    }

    public BankDTO selectBank(List<BankDTO> banks) {
        System.out.println("  [수취 은행 선택] (0 입력 시 미지정)");
        for (int i = 0; i < banks.size(); i++) {
            BankDTO b = banks.get(i);
            System.out.printf("  %d. %s (%s)%n", i + 1, b.getBankName(), b.getBankCode());
        }
        int sel = ConsoleUtil.readMenu("  선택: ", 0, banks.size());
        return sel == 0 ? null : banks.get(sel - 1);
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
}
