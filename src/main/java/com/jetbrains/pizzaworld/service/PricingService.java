package com.jetbrains.pizzaworld.service;

import com.jetbrains.pizzaworld.model.Pizza;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Prices an order: the pizzas plus a delivery fee.
 * <p>
 * All arithmetic is done in integer cents to avoid floating-point rounding errors.
 * Pizza prices (dollars, possibly with sub-cent digits) are summed and the combined
 * subtotal is rounded to cents once, exactly as before; delivery and total are then
 * integer cents. The dollar methods ({@link #subtotal}, {@link #deliveryFee},
 * {@link #total}) only convert at the boundary, so the API keeps returning dollars.
 */
@Service
public class PricingService {

    static final long FREE_DELIVERY_FROM_CENTS = 2500;
    static final long DELIVERY_FEE_CENTS = 350;

    /**
     * Sum of the pizza prices, in cents. The prices are summed first and the combined
     * subtotal is rounded to cents once, so sub-cent prices (such as 12.497) price an
     * order the same as before: two of them make 2499 cents, not 2500.
     */
    public long subtotalCents(List<Pizza> pizzas) {
        return toCents(pizzas.stream().mapToDouble(Pizza::getPrice).sum());
    }

    /** Delivery fee in cents; delivery is free from {@value #FREE_DELIVERY_FROM_CENTS} cents. */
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

    /** Delivery fee in dollars for a subtotal in dollars. */
    public double deliveryFee(double subtotal) {
        return toDollars(deliveryFeeCents(toCents(subtotal)));
    }

    /** What the customer pays, in dollars: subtotal plus delivery fee. */
    public double total(List<Pizza> pizzas) {
        return toDollars(totalCents(pizzas));
    }

    static long toCents(double dollars) {
        return Math.round(dollars * 100);
    }

    static double toDollars(long cents) {
        return cents / 100.0;
    }
}
