package com.jetbrains.pizzaworld.repository;

import com.jetbrains.pizzaworld.model.PizzaOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<PizzaOrder, Long> {

    List<PizzaOrder> findByCustomerNameContainingIgnoreCaseOrderByCreatedAtDesc(String customerName);
}
