package org.example.orderservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//@Configuration
public class HeadersConfig {

    public static final String HEADERS_EXCHANGE_NAME = "orders_headers_exchange";

    @Bean
    public HeadersExchange ordersHeadersExchange() {
        return new HeadersExchange(HEADERS_EXCHANGE_NAME);
    }

    @Bean
    public Queue priorityProcessingQueue() {
        return new Queue("priority_processing_queue");
    }

    @Bean
    public Binding multiLayerBinding(Queue priorityProcessingQueue, HeadersExchange ordersHeadersExchange) {
        Map<String, Object> headerValues = new HashMap<>();
        headerValues.put("x-customer-tier", "VIP");
        headerValues.put("x-order-type", "EXPEDITE"); // Zamówienie ekspresowe
        headerValues.put("x-match", "any"); // KLUCZOWY MOMENT: ANY oznacza VIP LUB EKSPRES

        return BindingBuilder.bind(priorityProcessingQueue)
                .to(ordersHeadersExchange)
                .whereAll(headerValues).match(); // Mimo nazwy 'whereAll', parametr x-match=any to nadpisze
    }

    private final List<String> priorityTiers = List.of("VIP", "SUPER_PERSON", "ADMIN", "PARTNER");

    @Bean
    public Declarables multiVipBindings(Queue priorityProcessingQueue, HeadersExchange exchange) {
        List<Binding> bindings = priorityTiers.stream()
                .map(tier -> BindingBuilder.bind(priorityProcessingQueue)
                        .to(exchange)
                        .where("x-customer-tier").matches(tier))
                .toList();

        return new Declarables(bindings); // Declarables to taki "kontener" na wiele Beanów
    }
}
