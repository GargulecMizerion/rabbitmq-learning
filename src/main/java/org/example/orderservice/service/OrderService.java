package org.example.orderservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservice.config.FanoutConfig;
import org.example.orderservice.dto.OrderCreatedEvent;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final RabbitTemplate rabbitTemplate;

    public void createOrder(double amount, String email) {
        String orderId = UUID.randomUUID().toString();

        log.info("[ORDER SERVICE] - złożono nowe zamówienie: {}", orderId);

        OrderCreatedEvent event = new OrderCreatedEvent(orderId, amount, email);
        // Moge wybrać dokładny exchange na którego chcę wysłać, dodać routing key i przekazać obiekt który chcę wysłać
        rabbitTemplate.convertAndSend(FanoutConfig.EXCHANGE_ORDER_EVENTS, "", event);
    }
}
