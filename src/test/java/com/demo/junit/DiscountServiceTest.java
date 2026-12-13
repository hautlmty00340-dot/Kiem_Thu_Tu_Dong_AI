package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountServiceTest {
    private final DiscountService service = new DiscountService();

    @Test
    void tcJu01_priceWithoutBulkDiscountOrCoupon() {
        double actual = service.calculateFinalPrice(100_000, 4, "");

        assertEquals(400_000.0, actual, 0.001);
    }

    @Test
    void tcJu12_sale10ShouldNotApplyWhenAfterBulkIsBelowThreshold() {
        double actual = service.calculateFinalPrice(100_000, 5, "SALE10");

        assertEquals(475_000.0, actual, 0.001,
                "After the 5% bulk discount, 475,000 VND is below the 500,000 VND coupon threshold");
    }
}
