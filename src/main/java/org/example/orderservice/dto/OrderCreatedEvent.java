package org.example.orderservice.dto;

public record OrderCreatedEvent(String orderId, double totalAmount, String customerEmail) {
}
