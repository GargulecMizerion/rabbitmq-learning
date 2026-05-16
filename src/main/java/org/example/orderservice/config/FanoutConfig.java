package org.example.orderservice.config;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class FanoutConfig {

    public static final String EXCHANGE_ORDER_EVENTS = "order_events_fanout";

    // FANOUT
    @Bean
    public FanoutExchange orderEventsExchange() {
        return new FanoutExchange(EXCHANGE_ORDER_EVENTS);
    }

    // QUEUES
    @Bean
    public Queue inventoryQueue() {
        return new Queue("inventory_queue");
    }

    @Bean
    public Queue analyticsQueue() {
        return new Queue("analytics_queue");
    }

    @Bean
    public Queue marketingQueue() {
        return new Queue("marketing_queue");
    }

    @Bean
    public Binding inventoryQueueToOrderEventsExchangeBinding(Queue inventoryQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(inventoryQueue).to(exchange);
    }

    // BINDINGS
    @Bean
    public Binding analyticsQueueToOrderEventsExchangeBinding(Queue analyticsQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(analyticsQueue).to(exchange);
    }

    @Bean
    public Binding marketingQueueToOrderEventsExchangeBinding(Queue marketingQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(marketingQueue).to(exchange);
    }

    @Bean
    public JacksonJsonMessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
