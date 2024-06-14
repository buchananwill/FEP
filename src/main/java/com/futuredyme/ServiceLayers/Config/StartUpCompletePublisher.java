package com.futuredyme.ServiceLayers.Config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class StartUpCompletePublisher {


    private final ApplicationEventPublisher publisher;

    public StartUpCompletePublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostConstruct
    public void publishEvent() {
        // publish after the context is fully loaded
        this.publisher.publishEvent(new AfterStartupEvent(this));
    }
}