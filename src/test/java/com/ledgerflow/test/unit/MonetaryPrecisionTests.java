package com.ledgerflow.test.unit;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class MonetaryPrecisionTests {

    @Test
    void testBigDecimalPrecision() {
        BigDecimal amount1 = new BigDecimal("100.50");
        BigDecimal amount2 = new BigDecimal("100.50");
        assertEquals(0, amount1.compareTo(amount2));
    }

    @Test
    void testBigDecimalAddition() {
        BigDecimal a = new BigDecimal("0.1");
        BigDecimal b = new BigDecimal("0.2");
        BigDecimal result = a.add(b);
        assertEquals(new BigDecimal("0.3"), result);
    }

    @Test
    void testBigDecimalScalePrecision() {
        BigDecimal amount = new BigDecimal("100.5");
        BigDecimal scaled = amount.setScale(2, java.math.RoundingMode.HALF_UP);
        assertEquals(new BigDecimal("100.50"), scaled);
    }

    @Test
    void testZeroComparison() {
        BigDecimal zero = new BigDecimal("0.00");
        assertEquals(0, zero.compareTo(BigDecimal.ZERO));
    }

    @Test
    void testNegativeAmount() {
        BigDecimal amount = new BigDecimal("-50.00");
        assertTrue(amount.compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    void testLargeAmount() {
        BigDecimal amount = new BigDecimal("999999999.99");
        assertTrue(amount.compareTo(new BigDecimal("999999999.98")) > 0);
    }
}
