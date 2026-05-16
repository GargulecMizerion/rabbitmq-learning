package org.example.orderservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservice.config.TopicConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final RabbitTemplate rabbitTemplate;

    public void processPayment(String method, String status) {
        String routingKey = String.format("payment.%s.%s", method, status);
        String message = String.format("Status płatności dla %s: %s", method, status);
        rabbitTemplate.convertAndSend(TopicConfig.EXCHANGE_PAYMENTS, routingKey, message);
        log.info(">>> Wysłano wiadomość z kluczem: {}", routingKey);
    }
}
