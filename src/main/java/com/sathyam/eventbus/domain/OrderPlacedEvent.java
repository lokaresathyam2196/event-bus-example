package com.sathyam.eventbus.domain;

public class OrderPlacedEvent implements Event {
    private final String orderId;
    private final String emailId;

    public OrderPlacedEvent(String orderId, String emailId) {
        this.orderId = orderId;
        this.emailId = emailId;
    }
}
