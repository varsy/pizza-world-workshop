package com.jetbrains.pizzaworld.service;

import com.jetbrains.pizzaworld.model.Pizza;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Prices an order: the pizzas plus a delivery fee. All internal amounts are integer cents;
 * the dollar methods convert only at the boundary so the API keeps returning dollars.
 */
@Service
public class PricingService {

    static final long FREE_DELIVERY_FROM_CENTS = 2500;
    static final long DELIVERY_FEE_CENTS = 350;

    /** Sum of the pizza prices, in cents (rounded half-up once, on the exact sum). */
    public long subtotalCents(List<Pizza> pizzas) {
        BigDecimal sum = pizzas.stream()
                .map(p -> BigDecimal.valueOf(p.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    /** Delivery is free from {@value #FREE_DELIVERY_FROM_CENTS} cents. */
    public long deliveryFeeCents(long subtotalCents) {
        return subtotalCents >= FREE_DELIVERY_FROM_CENTS ? 0 : DELIVERY_FEE_CENTS;
    }

    /** What the customer pays, in cents: subtotal plus delivery fee. */
    public long totalCents(List<Pizza> pizzas) {
        long subtotal = subtotalCents(pizzas);
        return subtotal + deliveryFeeCents(subtotal);
    }

    /** Sum of the pizza prices, in dollars. */
    public double subtotal(List<Pizza> pizzas) {
        return toDollars(subtotalCents(pizzas));
    }

    /** What the customer pays, in dollars. */
    public double total(List<Pizza> pizzas) {
        return toDollars(totalCents(pizzas));
    }

    private static double toDollars(long cents) {
        return cents / 100.0;
    }
}
