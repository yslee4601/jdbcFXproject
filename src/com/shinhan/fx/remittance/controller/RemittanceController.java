package com.shinhan.fx.remittance.controller;

import java.math.BigDecimal;
import java.util.List;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.Session;
import com.shinhan.fx.common.dto.AccountDTO;
import com.shinhan.fx.common.dto.BankDTO;
import com.shinhan.fx.common.dto.CountryDTO;
import com.shinhan.fx.remittance.dto.BeneficiaryDTO;
import com.shinhan.fx.remittance.dto.IncomingRemittanceDTO;
import com.shinhan.fx.remittance.service.RemittanceService;
import com.shinhan.fx.remittance.view.RemittanceView;

/** 송금 메뉴 흐름 제어. */
public class RemittanceController {

    private final RemittanceService service = new RemittanceService();
    private final RemittanceView view = new RemittanceView();

    public void start() {
        while (true) {
            ConsoleUtil.title("[외환] 송금");
            System.out.println("  1. 해외송금 신청");
            System.out.println("  2. 외화송금 내역조회");
            System.out.println("  3. 받을 외화송금 입금");
            System.out.println("  4. 수취인 등록");
            System.out.println("  0. 이전 메뉴");
            int sel = ConsoleUtil.readMenu("  선택: ", 0, 4);
            try {
                switch (sel) {
                    case 1 -> send();
                    case 2 -> view.printRemittances(service.getRemittances(Session.getCustomerId()));
                    case 3 -> creditIncoming();
                    case 4 -> registerBeneficiary();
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

    private void send() {
        ConsoleUtil.title("해외송금 신청");
        long customerId = Session.getCustomerId();

        List<BeneficiaryDTO> beneficiaries = service.getBeneficiaries(customerId);
        if (beneficiaries.isEmpty()) {
            System.out.println("  등록된 수취인이 없습니다. 먼저 수취인을 등록하세요.");
            BeneficiaryDTO b = inputBeneficiary(customerId);
            long id = service.registerBeneficiary(b);
            System.out.println("  수취인 등록 완료 (번호 " + id + ")");
            beneficiaries = service.getBeneficiaries(customerId);
        }
        System.out.println("  [수취인 선택]");
        view.printBeneficiaries(beneficiaries);
        long benId = ConsoleUtil.readInt("  수취인 번호: ");
        BeneficiaryDTO ben = beneficiaries.stream()
                .filter(x -> x.getBeneficiaryId() == benId).findFirst()
                .orElseThrow(() -> new AppException("선택한 수취인이 없습니다."));

        String currency = view.selectCurrency(service.getCurrencies());
        BigDecimal fxAmount = ConsoleUtil.readAmount("  송금 금액(" + currency + "): ");
        AccountDTO krwAcc = view.selectKrwAccount(service.getKrwAccounts(customerId));
        if (krwAcc == null) {
            throw new AppException("출금할 원화계좌가 없습니다.");
        }
        BigDecimal sendFee = ConsoleUtil.readAmount("  송금수수료(원): ");
        BigDecimal cableCharge = ConsoleUtil.readAmount("  전신료(원): ");
        String purpose = ConsoleUtil.readLine("  송금 목적(예: 유학,생활비): ");

        if (!ConsoleUtil.confirm("  송금을 신청할까요?")) {
            System.out.println("  취소했습니다.");
            return;
        }
        String result = service.sendRemittance(customerId, ben.getBeneficiaryId(), currency,
                fxAmount, krwAcc.getAccountId(), sendFee, cableCharge, purpose);
        System.out.println("\n  [완료] " + result);
    }

    private void creditIncoming() {
        long customerId = Session.getCustomerId();
        List<IncomingRemittanceDTO> pending = service.getIncomingPending(customerId);
        view.printIncoming(pending);
        if (pending.isEmpty()) {
            return;
        }
        long incomingId = ConsoleUtil.readInt("  입금 처리할 번호: ");
        boolean exists = pending.stream().anyMatch(i -> i.getIncomingId() == incomingId);
        if (!exists) {
            throw new AppException("선택한 받을송금 건이 없습니다.");
        }
        if (!ConsoleUtil.confirm("  외화계좌로 입금 처리할까요?")) {
            System.out.println("  취소했습니다.");
            return;
        }
        String result = service.creditIncoming(customerId, incomingId);
        System.out.println("\n  [완료] " + result);
    }

    private void registerBeneficiary() {
        ConsoleUtil.title("수취인 등록");
        long customerId = Session.getCustomerId();
        BeneficiaryDTO dto = inputBeneficiary(customerId);
        long id = service.registerBeneficiary(dto);
        System.out.println("\n  [완료] 수취인 등록 완료 (번호 " + id + ")");
    }

    /** 수취인 입력 폼. */
    private BeneficiaryDTO inputBeneficiary(long customerId) {
        CountryDTO country = view.selectCountry(service.getCountries());
        BankDTO bank = view.selectBank(service.getBanks());
        String name = ConsoleUtil.readLine("  수취인명(영문): ");
        String accountNo = ConsoleUtil.readLine("  수취인 계좌번호: ");
        String swift = ConsoleUtil.readLine("  SWIFT 코드(선택): ");
        String address = ConsoleUtil.readLine("  수취인 주소(선택): ");

        BeneficiaryDTO dto = new BeneficiaryDTO();
        dto.setCustomerId(customerId);
        dto.setCountryCode(country.getCountryCode());
        dto.setBankCode(bank == null ? null : bank.getBankCode());
        dto.setBeneficiaryName(name);
        dto.setAccountNo(accountNo);
        dto.setSwiftCode(swift.isBlank() ? null : swift);
        dto.setAddress(address.isBlank() ? null : address);
        return dto;
    }
}
