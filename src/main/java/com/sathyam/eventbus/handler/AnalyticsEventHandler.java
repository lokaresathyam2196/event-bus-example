package com.sathyam.eventbus.handler;

import com.sathyam.eventbus.domain.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AnalyticsEventHandler implements EventHandler<OrderPlacedEvent> {

    @Override
    public void handle(OrderPlacedEvent event) {
        log.info("AnalyticsServiceEventHandler OrderPlacedEvent received");
    }
}
