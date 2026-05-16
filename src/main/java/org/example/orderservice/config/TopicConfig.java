package org.example.orderservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class TopicConfig {

    public static final String EXCHANGE_PAYMENTS = "payments_topic_exchange";

    @Bean
    public TopicExchange paymentsExchange() {
        return new TopicExchange(EXCHANGE_PAYMENTS);
    }

    @Bean
    public Queue paymentAllQueue() {
        return new Queue("payment_all_history");
    }

    @Bean
    public Queue paymentErrorQueue() {
        return new Queue("payment_error_alerts");
    }

    @Bean
    public Binding bindAll(Queue paymentAllQueue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(paymentAllQueue).to(paymentsExchange).with("payment.#");
    }

    @Bean
    public Binding bindErrors(Queue paymentErrorQueue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(paymentErrorQueue).to(paymentsExchange).with("payment.*.error");
    }
}
