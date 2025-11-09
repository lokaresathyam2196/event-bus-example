package com.sathyam.eventbus.service;

import com.sathyam.eventbus.domain.Event;
import com.sathyam.eventbus.handler.EventHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Qualifier("EventBus")
public class EventBus {
    private final Map<Class<? extends Event>, List<EventHandler<? extends Event>>> handlers = new HashMap<>();

    public <E extends Event> void register(Class<E> eventClass, EventHandler<E> handler) {
        handlers.computeIfAbsent(eventClass, k -> new ArrayList<>()).add(handler);
    }

    public <E extends Event> void publish(E event) {
        List<EventHandler<? extends Event>> eventHandlers = handlers.get(event.getClass());
        if (eventHandlers != null) {
            for (EventHandler<? extends Event> handler : eventHandlers) {
                ((EventHandler<E>) handler).handle(event);
            }
        }
    }
}
