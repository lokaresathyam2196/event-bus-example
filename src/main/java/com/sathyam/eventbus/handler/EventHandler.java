package com.sathyam.eventbus.handler;

import com.sathyam.eventbus.domain.Event;

public interface EventHandler<E extends Event> {
    void handle(E event);
}
