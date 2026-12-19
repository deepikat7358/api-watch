
package com.apiwatch.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class AlertEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public AlertEventPublisher(
            ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publish(AlertEventCreatedEvent event) {
        eventPublisher.publishEvent(event);
    }
}

