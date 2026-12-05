package com.jetbrains.pizzaworld;

import com.jayway.jsonpath.JsonPath;
import com.jetbrains.pizzaworld.model.Pizza;
import com.jetbrains.pizzaworld.repository.OrderRepository;
import com.jetbrains.pizzaworld.repository.PizzaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PizzaRepository pizzaRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldCreateOrder() throws Exception {
        Pizza pizza = pizzaRepository.findAll().getFirst();
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"John\",\"pizzaIds\":[" + pizza.getId() + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("John"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldPriceOrder() throws Exception {
        Pizza margherita = pizzaRepository.findAll().stream()
                .filter(p -> p.getName().equals("Margherita")).findFirst().orElseThrow();
        // 8.99 + 3.50 delivery
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Priya\",\"pizzaIds\":[" + margherita.getId() + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(12.49))
                .andExpect(jsonPath("$.loyaltyPoints").value(12));
    }

    @Test
    void shouldSearchOrdersByCustomerName() throws Exception {
        Pizza pizza = pizzaRepository.findAll().getFirst();
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Fatima Al Mansoori\",\"pizzaIds\":[" + pizza.getId() + "]}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/search").param("customer", "mansoori"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].customerName").value("Fatima Al Mansoori"));
    }

    @Test
    void shouldRejectOrderWithNoPizzas() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"John\",\"pizzaIds\":[999]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldKeepQuantitiesWhenTheSamePizzaIsOrderedTwice() throws Exception {
        long margherita = pizzaId("Margherita");
        long diavola = pizzaId("Diavola");
        // 8.99 + 8.99 + 11.99 = 29.97, free delivery
        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Omar\",\"pizzaIds\":[" + margherita + "," + margherita + "," + diavola + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pizzas.length()").value(3))
                .andExpect(jsonPath("$.total").value(29.97))
                .andReturn().getResponse().getContentAsString();

        Number orderId = JsonPath.read(response, "$.id");
        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pizzas.length()").value(3));
    }

    @Test
    void shouldRejectOrderWithAnUnknownPizza() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Omar\",\"pizzaIds\":[" + pizzaId("Margherita") + ",999]}"))
                .andExpect(status().isBadRequest());
    }

    private long pizzaId(String name) {
        return pizzaRepository.findAll().stream()
                .filter(p -> p.getName().equals(name)).findFirst().orElseThrow().getId();
    }

    @Test
    void shouldTreatSearchTextAsDataNotSql() throws Exception {
        mockMvc.perform(get("/api/orders/search").param("customer", "zzz' OR '1'='1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldUpdateOrderStatus() throws Exception {
        Pizza pizza = pizzaRepository.findAll().getFirst();
        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Jane\",\"pizzaIds\":[" + pizza.getId() + "]}"))
                .andReturn().getResponse().getContentAsString();

        String orderId = response.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(patch("/api/orders/" + orderId + "/status?status=CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void shouldReturnAllOrders() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk());
    }
}
