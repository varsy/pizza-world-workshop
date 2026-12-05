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
        assertEquals(1998, pricingService.subtotal(pizzas));
        assertEquals(2348, pricingService.total(pizzas));
    }

    @Test
    void shouldDeliverLargeOrdersForFree() {
        List<Pizza> pizzas = List.of(pizza(12.99), pizza(12.99));
        assertEquals(2598, pricingService.total(pizzas));
    }

    @Test
    void shouldNotAccumulateRoundingErrors() {
        List<Pizza> pizzas = List.of(pizza(10.10), pizza(10.10), pizza(10.10));
        assertEquals(3030, pricingService.total(pizzas));
    }
}
