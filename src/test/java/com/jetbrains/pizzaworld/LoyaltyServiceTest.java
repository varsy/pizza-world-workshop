package com.jetbrains.pizzaworld;

import com.jetbrains.pizzaworld.model.Pizza;
import com.jetbrains.pizzaworld.service.LoyaltyService;
import com.jetbrains.pizzaworld.service.PricingService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoyaltyServiceTest {

    private final LoyaltyService loyaltyService = new LoyaltyService(new PricingService());

    private static Pizza pizza(double price) {
        return new Pizza("Test", "Test", price, "Medium");
    }

    @Test
    void shouldAwardOnePointPerFullDollar() {
        // 10.99 + 8.99 + 3.50 delivery = 23.48
        assertEquals(23, loyaltyService.pointsFor(List.of(pizza(10.99), pizza(8.99))));
    }
}
