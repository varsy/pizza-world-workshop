package com.jetbrains.pizzaworld.repository;

import com.jetbrains.pizzaworld.model.Pizza;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

    List<Pizza> findAllByOrderByRatingDescNameAsc(Pageable pageable);
}
