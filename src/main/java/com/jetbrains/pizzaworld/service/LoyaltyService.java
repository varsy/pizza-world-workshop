package com.jetbrains.pizzaworld.service;

import com.jetbrains.pizzaworld.model.Pizza;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Loyalty programme: a customer earns one point for every full dollar they pay.
 */
@Service
public class LoyaltyService {

    private final PricingService pricingService;

    public LoyaltyService(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    /** Points earned for an order of these pizzas: one per full dollar of the total. */
    public int pointsFor(List<Pizza> pizzas) {
        // total() is in cents
        return (int) (pricingService.total(pizzas) / 100);
    }
}
