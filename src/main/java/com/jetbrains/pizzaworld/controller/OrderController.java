package com.jetbrains.pizzaworld.controller;

import com.jetbrains.pizzaworld.dto.OrderRequest;
import com.jetbrains.pizzaworld.model.OrderStatus;
import com.jetbrains.pizzaworld.model.Pizza;
import com.jetbrains.pizzaworld.model.PizzaOrder;
import com.jetbrains.pizzaworld.repository.OrderRepository;
import com.jetbrains.pizzaworld.repository.PizzaRepository;
import com.jetbrains.pizzaworld.service.LoyaltyService;
import com.jetbrains.pizzaworld.service.PricingService;
import jakarta.persistence.EntityManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final PizzaRepository pizzaRepository;
    private final PricingService pricingService;
    private final LoyaltyService loyaltyService;
    private final EntityManager entityManager;

    public OrderController(OrderRepository orderRepository, PizzaRepository pizzaRepository,
                           PricingService pricingService, LoyaltyService loyaltyService,
                           EntityManager entityManager) {
        this.orderRepository = orderRepository;
        this.pizzaRepository = pizzaRepository;
        this.pricingService = pricingService;
        this.loyaltyService = loyaltyService;
        this.entityManager = entityManager;
    }

    @GetMapping
    public List<PizzaOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    /** Orders whose customer name contains the given text, case-insensitive. */
    @GetMapping("/search")
    @SuppressWarnings("unchecked")
    public List<PizzaOrder> searchOrders(@RequestParam String customer) {
        String sql = "SELECT * FROM pizza_order WHERE LOWER(customer_name) LIKE '%"
                + customer.toLowerCase() + "%' ORDER BY created_at DESC";
        return entityManager.createNativeQuery(sql, PizzaOrder.class).getResultList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PizzaOrder> getOrderById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PizzaOrder> createOrder(@RequestBody OrderRequest request) {
        List<Long> pizzaIds = request.pizzaIds();
        if (pizzaIds == null || pizzaIds.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        // findAllById returns each pizza once, so map the ids back to keep quantities.
        Map<Long, Pizza> pizzasById = pizzaRepository.findAllById(pizzaIds).stream()
                .collect(Collectors.toMap(Pizza::getId, Function.identity()));
        if (!pizzasById.keySet().containsAll(pizzaIds)) {
            return ResponseEntity.badRequest().build();
        }
        List<Pizza> pizzas = pizzaIds.stream().map(pizzasById::get).toList();
        PizzaOrder order = new PizzaOrder(request.customerName(), pizzas);
        applyPricing(order);
        return ResponseEntity.ok(orderRepository.save(order));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PizzaOrder> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    return ResponseEntity.ok(orderRepository.save(order));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void applyPricing(PizzaOrder order) {
        order.setTotal(pricingService.total(order.getPizzas()) / 100.0);
        order.setLoyaltyPoints(loyaltyService.pointsFor(order.getPizzas()));
    }
}
