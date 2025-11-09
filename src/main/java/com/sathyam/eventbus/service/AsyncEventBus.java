package com.sathyam.eventbus.service;

import com.sathyam.eventbus.domain.Event;
import com.sathyam.eventbus.handler.EventHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//@Component
//@Qualifier("AsyncEventBus")
public class AsyncEventBus extends EventBus {
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    @Override
    public <E extends Event> void publish(E event) {
//        List<EventHandler<? extends Event>> eventHandlers = handlers.get(event.getClass());
//        if (eventHandlers != null) {
//            for (EventHandler<? extends Event> handler : eventHandlers) {
//                executor.submit(() -> ((EventHandler<E>) handler).handle(event));
//            }
//        }
    }
}