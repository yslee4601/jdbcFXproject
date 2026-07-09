package com.shinhan.fx.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 환율 계산 공통 유틸 (외화 ↔ 원화 환산). */
public class FxCalc {

    private FxCalc() {
    }

    /**
     * 외화금액 → 원화금액. 환율 고시단위(USD=1, JPY=100)를 반영하고 소수 2자리 반올림.
     * krw = fxAmount * rate / unit
     */
    public static BigDecimal toKrw(BigDecimal fxAmount, BigDecimal rate, int unit) {
        int u = unit <= 0 ? 1 : unit;
        return fxAmount.multiply(rate)
                       .divide(BigDecimal.valueOf(u), 2, RoundingMode.HALF_UP);
    }

    /** null 이면 fallback 반환. */
    public static BigDecimal nvl(BigDecimal v, BigDecimal fallback) {
        return v != null ? v : fallback;
    }
}
