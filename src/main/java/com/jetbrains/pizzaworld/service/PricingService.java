package com.jetbrains.pizzaworld.service;

import com.jetbrains.pizzaworld.model.Pizza;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Prices an order: the pizzas plus a delivery fee. All amounts are in dollars.
 */
@Service
public class PricingService {

    static final double FREE_DELIVERY_FROM = 25.00;
    static final double DELIVERY_FEE = 3.50;

    /** Sum of the pizza prices, in dollars. */
    public double subtotal(List<Pizza> pizzas) {
        return round(pizzas.stream().mapToDouble(Pizza::getPrice).sum());
    }

    /** Delivery is free from {@value #FREE_DELIVERY_FROM} dollars. */
    public double deliveryFee(double subtotal) {
        return subtotal >= FREE_DELIVERY_FROM ? 0.0 : DELIVERY_FEE;
    }

    /** What the customer pays, in dollars: subtotal plus delivery fee. */
    public double total(List<Pizza> pizzas) {
        double subtotal = subtotal(pizzas);
        return round(subtotal + deliveryFee(subtotal));
    }

    private static double round(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
