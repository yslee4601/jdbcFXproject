package com.shinhan.fx.common;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Scanner;

/**
 * 콘솔 입출력 헬퍼. (View 계층에서 공통 사용)
 * - 단일 Scanner 공유 (System.in 은 한 번만 열어야 안전)
 * - 정수/실수/문자열 입력, 금액 포맷, 구분선/제목 출력 등
 */
public class ConsoleUtil {

    private static final Scanner SC = new Scanner(System.in);
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.##");
    private static final DecimalFormat RATE = new DecimalFormat("#,##0.0000");

    private ConsoleUtil() {
    }

    /* ===================== 입력 ===================== */

    /** 프롬프트 출력 후 한 줄 입력(trim). */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        String s = SC.nextLine();
        return s == null ? "" : s.trim();
    }

    /** 정수 입력 - 잘못 입력하면 재입력. */
    public static int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  ! 숫자를 입력하세요.");
            }
        }
    }

    /** 메뉴 선택용 정수 (범위 검증). */
    public static int readMenu(String prompt, int min, int max) {
        while (true) {
            int v = readInt(prompt);
            if (v >= min && v <= max) {
                return v;
            }
            System.out.println("  ! " + min + " ~ " + max + " 사이로 선택하세요.");
        }
    }

    /** 금액/수량 입력 - 양수 BigDecimal. */
    public static BigDecimal readAmount(String prompt) {
        while (true) {
            String s = readLine(prompt).replace(",", "");
            try {
                BigDecimal v = new BigDecimal(s);
                if (v.signum() <= 0) {
                    System.out.println("  ! 0보다 큰 금액을 입력하세요.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("  ! 올바른 금액을 입력하세요.");
            }
        }
    }

    /** Y/N 확인. */
    public static boolean confirm(String prompt) {
        String s = readLine(prompt + " (Y/N): ");
        return s.equalsIgnoreCase("Y");
    }

    /** 엔터 대기. */
    public static void pause() {
        readLine("\n[엔터를 누르면 계속합니다] ");
    }

    /* ===================== 출력 ===================== */

    public static void title(String text) {
        System.out.println();
        line();
        System.out.println("  " + text);
        line();
    }

    public static void line() {
        System.out.println("============================================================");
    }

    public static void thinLine() {
        System.out.println("------------------------------------------------------------");
    }

    /** 금액 포맷 (#,##0.##). */
    public static String money(BigDecimal v) {
        return v == null ? "-" : MONEY.format(v);
    }

    /** 환율 포맷 (#,##0.0000). */
    public static String rate(BigDecimal v) {
        return v == null ? "-" : RATE.format(v);
    }
}
