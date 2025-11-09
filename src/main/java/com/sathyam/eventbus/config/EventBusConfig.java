package com.sathyam.eventbus.config;

import com.sathyam.eventbus.domain.OrderPlacedEvent;
import com.sathyam.eventbus.handler.AnalyticsEventHandler;
import com.sathyam.eventbus.handler.BillingEventHandler;
import com.sathyam.eventbus.handler.NotificationEventHandler;
import com.sathyam.eventbus.service.EventBus;
import com.sathyam.eventbus.service.OrderService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBusConfig {
    @Autowired
    OrderService orderService;

    public EventBusConfig(@Qualifier("EventBus") EventBus bus,
                          NotificationEventHandler notification,
                          AnalyticsEventHandler analytics,
                          BillingEventHandler billing) {
        bus.register(OrderPlacedEvent.class, notification);
        bus.register(OrderPlacedEvent.class, analytics);
        bus.register(OrderPlacedEvent.class, billing);
    }

    @PostConstruct
    public void init() {
        System.out.println("here");
        orderService.placeOrder("order id", "sathyam");
    }
}
