package com.jetbrains.pizzaworld.service;

import com.jetbrains.pizzaworld.model.Pizza;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Prices an order: the pizzas plus a delivery fee. All amounts are in integer cents,
 * so sums never pick up floating-point rounding errors.
 */
@Service
public class PricingService {

    static final long FREE_DELIVERY_FROM_CENTS = 2500;
    static final long DELIVERY_FEE_CENTS = 350;

    /** Sum of the pizza prices, in cents. */
    public long subtotal(List<Pizza> pizzas) {
        return pizzas.stream().mapToLong(pizza -> toCents(pizza.getPrice())).sum();
    }

    /** Delivery is free from 25 dollars. */
    public long deliveryFee(long subtotal) {
        return subtotal >= FREE_DELIVERY_FROM_CENTS ? 0 : DELIVERY_FEE_CENTS;
    }

    /** What the customer pays, in cents: subtotal plus delivery fee. */
    public long total(List<Pizza> pizzas) {
        long subtotal = subtotal(pizzas);
        return subtotal + deliveryFee(subtotal);
    }

    private static long toCents(double dollars) {
        return Math.round(dollars * 100);
    }
}
