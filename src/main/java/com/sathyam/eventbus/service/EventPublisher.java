package com.sathyam.eventbus.service;

import com.sathyam.eventbus.domain.Event;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

    private final EventBus eventBus;

    public EventPublisher(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void publish(Event event) {
        eventBus.publish(event);
    }
}
