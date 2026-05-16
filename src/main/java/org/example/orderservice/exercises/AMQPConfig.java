package org.example.orderservice.exercises;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class AMQPConfig {

    // PRODUCTS
    public static final String PRODUCTS_UPDATE_EXCHANGE = "products.updates";
    public static final String EMAIL_NOTIFICATIONS_QUEUE = "email.notification.q";
    public static final String PUSH_NOTIFICATIONS_QUEUE = "push.notification.q";

    // LOGS
    public static final String FLEET_LOGS_EXCHANGE = "fleet.logs";
    public static final String POLAND_LOGS_QUEUE = "poland.all.q";
    public static final String CRITICAL_TRUCKS_LOGS_QUEUE = "global.trucks.critical.q";
    public static final String ALL_LOGS_QUEUE = "everything.q";

    // STORAGE
    public static final String STORAGE_MANAGEMENT_EXCHANGE = "storage.management";
    public static final String SPECIAL_HANDLING_QUEUE = "special.handling.q";

    // ORDERS
    public static final String ORDERS_DELIVERY_EXCHANGE = "orders.delivery";
    public static final String URGENT_ORDERS_QUEUE = "urgent.orders.q";

    // QUEUES
    @Bean
    public Queue emailNotificationsQueue() {
        return new Queue(EMAIL_NOTIFICATIONS_QUEUE);
    }

    @Bean
    public Queue pushNotificationsQueue() {
        return new Queue(PUSH_NOTIFICATIONS_QUEUE);
    }

    @Bean
    public Queue polandLogsQueue() {
        return new Queue(POLAND_LOGS_QUEUE);
    }

    @Bean
    public Queue criticalTrucksLogsQueue() {
        return new Queue(CRITICAL_TRUCKS_LOGS_QUEUE);
    }

    @Bean
    public Queue allLogsQueue() {
        return new Queue(ALL_LOGS_QUEUE);
    }

    @Bean
    public Queue specialHandlingQueue() {
        return new Queue(SPECIAL_HANDLING_QUEUE);
    }

    @Bean
    public Queue urgentOrdersQueue() {
        return new Queue(URGENT_ORDERS_QUEUE);
    }

    // EXCHANGES
    @Bean
    public FanoutExchange notificationsExchange() {
        return new FanoutExchange(PRODUCTS_UPDATE_EXCHANGE);
    }

    @Bean
    public TopicExchange fleetLogsExchange() {
        return new TopicExchange(FLEET_LOGS_EXCHANGE);
    }

    @Bean
    public HeadersExchange storageManagementExchange() {
        return new HeadersExchange(STORAGE_MANAGEMENT_EXCHANGE);
    }

    @Bean
    public HeadersExchange ordersDeliveryExchange() {
        return new HeadersExchange(ORDERS_DELIVERY_EXCHANGE);
    }

    // BINDUNGS
    @Bean
    public Binding bindEmailNotificationQueueToNotificationsExchange(Queue emailNotificationsQueue, FanoutExchange notificationsExchange) {
        return BindingBuilder.bind(emailNotificationsQueue).to(notificationsExchange);
    }

    @Bean
    public Binding bindPolandLogsQueueToFleetLogsExchange(Queue polandLogsQueue, TopicExchange fleetLogsExchange) {
        return BindingBuilder.bind(polandLogsQueue).to(fleetLogsExchange).with("auto.poland.#");
    }

    @Bean
    public Binding bindCriticalTrucksQueueToFleetLogsExchange(Queue criticalTrucksLogsQueue, TopicExchange fleetLogsExchange) {
        return BindingBuilder.bind(criticalTrucksLogsQueue).to(fleetLogsExchange).with("auto.*.truck.critical");
    }

    @Bean
    public Binding bindAllLogsQueueToFleetLogsExchange(Queue allLogsQueue, TopicExchange fleetLogsExchange) {
        return BindingBuilder.bind(allLogsQueue).to(fleetLogsExchange).with("#");
    }

    @Bean
    public Binding bindSpecialHandlingQueueToStorageManagementExchange(Queue specialHandlingQueue, HeadersExchange storageManagementExchange) {
        Map<String, Object> headers = new HashMap<>();
        headers.put("x-material", "glass");
        headers.put("x-fragile", "true");
        headers.put("x-match", "any");

        return BindingBuilder.bind(specialHandlingQueue).to(storageManagementExchange).whereAny(headers).match();
    }

    @Bean
    public Declarables bindUrgentOrdersQueueToOrdersDeliveryExchange(Queue urgentOrdersQueue, HeadersExchange ordersDeliveryExchange) {
        List<String> urgentOrdersClientsStatuses = List.of("VIP", "PLATINUM");
        List<Binding> bindings = urgentOrdersClientsStatuses.stream()
                .map(status -> {
                    Map<String, Object> headers = new HashMap<>();
                    headers.put("x-delivery", "express");
                    headers.put("x-client-status", status);
                    headers.put("x-match", "all");
                    return BindingBuilder.bind(urgentOrdersQueue).to(ordersDeliveryExchange).whereAll(headers).match();
                }).toList();
        return new Declarables(bindings);
    }
}
