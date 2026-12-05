package com.jetbrains.pizzaworld;

import com.jetbrains.pizzaworld.model.Pizza;
import com.jetbrains.pizzaworld.service.PricingService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    private static Pizza pizza(double price) {
        return new Pizza("Test", "Test", price, "Medium");
    }

    @Test
    void shouldAddDeliveryFeeToSmallOrders() {
        List<Pizza> pizzas = List.of(pizza(10.99), pizza(8.99));
        assertEquals(19.98, pricingService.subtotal(pizzas));
        assertEquals(23.48, pricingService.total(pizzas));
    }

    @Test
    void shouldDeliverLargeOrdersForFree() {
        List<Pizza> pizzas = List.of(pizza(12.99), pizza(12.99));
        assertEquals(25.98, pricingService.total(pizzas));
    }

    @Test
    void shouldNotAccumulateRoundingErrors() {
        List<Pizza> pizzas = List.of(pizza(10.10), pizza(10.10), pizza(10.10));
        assertEquals(30.30, pricingService.total(pizzas));
    }
}
