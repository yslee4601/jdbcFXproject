package com.shinhan.fx;

import com.shinhan.fx.common.AppException;
import com.shinhan.fx.common.ConsoleUtil;
import com.shinhan.fx.common.DBConnection;
import com.shinhan.fx.common.Session;
import com.shinhan.fx.common.dto.CustomerDTO;
import com.shinhan.fx.common.service.AuthService;
import com.shinhan.fx.deposit.controller.FxDepositController;
import com.shinhan.fx.exchange.controller.ExchangeController;
import com.shinhan.fx.exchg.controller.ExchangeOrderController;
import com.shinhan.fx.remittance.controller.RemittanceController;

/**
 * 신한은행 외환 미니뱅킹 - 콘솔 진입점.
 * 흐름: DB 연결 점검 → 로그인 → 외환 최상위 메뉴(환율/환전/송금/외화예금).
 */
public class Main {

    private final AuthService authService = new AuthService();
    private final ExchangeController exchangeController = new ExchangeController();
    private final ExchangeOrderController exchangeOrderController = new ExchangeOrderController();
    private final RemittanceController remittanceController = new RemittanceController();
    private final FxDepositController depositController = new FxDepositController();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        printWelcome();

        System.out.println("\nDB 연결을 확인합니다...");
        if (!DBConnection.testConnection()) {
            System.out.println("\nDB에 연결할 수 없습니다. 아래를 확인하세요:");
            System.out.println("  1) Oracle 11g XE 실행 여부 (localhost:1521, SID xe)");
            System.out.println("  2) db.properties 의 url/user/password");
            System.out.println("  3) sql 폴더의 스키마/시드 스크립트 실행 여부");
            System.out.println("\n프로그램을 종료합니다.");
            return;
        }
        System.out.println("DB 연결 성공!");

        if (!doLogin()) {
            System.out.println("\n프로그램을 종료합니다.");
            return;
        }
        mainMenu();
        System.out.println("\n이용해 주셔서 감사합니다. 신한은행 외환 미니뱅킹을 종료합니다.");
    }

    /** 로그인. 성공 true, 사용자가 종료 선택 시 false. */
    private boolean doLogin() {
        while (true) {
            ConsoleUtil.title("로그인");
            System.out.println("  (시연 계정: gildong)   종료하려면 'exit' 입력");
            String loginId = ConsoleUtil.readLine("  로그인 ID: ");
            if (loginId.equalsIgnoreCase("exit")) {
                return false;
            }
            try {
                CustomerDTO customer = authService.login(loginId);
                System.out.println("\n  " + customer.getName() + "님 환영합니다!");
                return true;
            } catch (AppException e) {
                System.out.println("  [로그인 실패] " + e.getMessage());
            }
        }
    }

    private void mainMenu() {
        while (true) {
            ConsoleUtil.title("신한은행 외환 (" + Session.getCustomer().getName() + "님)");
            System.out.println("  1. 환율");
            System.out.println("  2. 환전");
            System.out.println("  3. 송금");
            System.out.println("  4. 외화예금");
            System.out.println("  9. 로그아웃");
            System.out.println("  0. 종료");
            int sel = ConsoleUtil.readMenu("  메뉴 선택: ", 0, 9);
            switch (sel) {
                case 1 -> exchangeController.start();
                case 2 -> exchangeOrderController.start();
                case 3 -> remittanceController.start();
                case 4 -> depositController.start();
                case 9 -> {
                    Session.logout();
                    if (!doLogin()) {
                        return;
                    }
                }
                case 0 -> {
                    return;
                }
                default -> { /* 9 외 미사용 번호 없음 */ }
            }
        }
    }

    private void printWelcome() {
        ConsoleUtil.line();
        System.out.println("        신한은행 외환 미니뱅킹 (JDBC 콘솔)");
        System.out.println("        환율 · 환전 · 송금 · 외화예금");
        ConsoleUtil.line();
    }
}
