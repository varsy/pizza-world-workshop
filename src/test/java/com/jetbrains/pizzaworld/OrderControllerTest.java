package com.jetbrains.pizzaworld;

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
    void shouldPreserveTotalForSubCentPrices() throws Exception {
        long first = createPizza("Sub-cent A", 12.497);
        long second = createPizza("Sub-cent B", 12.497);
        // 12.497 + 12.497 = 24.994 -> 24.99, below free delivery: 24.99 + 3.50
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Ana\",\"pizzaIds\":[" + first + "," + second + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pizzas.length()").value(2))
                .andExpect(jsonPath("$.total").value(28.49));
    }

    private long createPizza(String name, double price) throws Exception {
        String response = mockMvc.perform(post("/api/pizzas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"description\":\"Test\",\"price\":" + price
                                + ",\"size\":\"Medium\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(response.replaceAll(".*\"id\":(\\d+).*", "$1"));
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
