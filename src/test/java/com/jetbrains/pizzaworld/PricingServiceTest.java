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

    @Test
    void shouldComputeAmountsInIntegerCents() {
        List<Pizza> pizzas = List.of(pizza(10.99), pizza(8.99));
        assertEquals(1998L, pricingService.subtotalCents(pizzas));
        assertEquals(350L, pricingService.deliveryFeeCents(1998L));
        assertEquals(2348L, pricingService.totalCents(pizzas));
    }

    @Test
    void shouldMakeDeliveryFreeFromExactlyTwentyFiveDollars() {
        List<Pizza> pizzas = List.of(pizza(12.50), pizza(12.50));
        assertEquals(0L, pricingService.deliveryFeeCents(2500L));
        assertEquals(350L, pricingService.deliveryFeeCents(2499L));
        assertEquals(25.00, pricingService.total(pizzas));
    }

    @Test
    void shouldSumManySmallPricesExactly() {
        List<Pizza> pizzas = java.util.Collections.nCopies(10, pizza(0.10));
        assertEquals(100L, pricingService.subtotalCents(pizzas));
        assertEquals(4.50, pricingService.total(pizzas));
    }

    @Test
    void shouldRoundCombinedSubtotalOfSubCentPricesOnce() {
        List<Pizza> pizzas = List.of(pizza(12.497), pizza(12.497));
        // 24.994 rounds to 2499 cents: below free delivery, so 3.50 is added
        assertEquals(2499L, pricingService.subtotalCents(pizzas));
        assertEquals(350L, pricingService.deliveryFeeCents(2499L));
        assertEquals(2849L, pricingService.totalCents(pizzas));
        assertEquals(28.49, pricingService.total(pizzas));
    }
}
