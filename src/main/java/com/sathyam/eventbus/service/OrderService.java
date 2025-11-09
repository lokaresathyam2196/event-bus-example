package com.sathyam.eventbus.service;

import com.sathyam.eventbus.domain.OrderPlacedEvent;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final EventPublisher publisher;

    public OrderService(EventPublisher publisher) {
        this.publisher = publisher;
    }

    public void placeOrder(String orderId, String email) {
        // business logic here
        publisher.publish(new OrderPlacedEvent(orderId, email));
    }
}
