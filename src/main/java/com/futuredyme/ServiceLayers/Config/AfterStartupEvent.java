package com.futuredyme.ServiceLayers.Config;

import org.springframework.context.ApplicationEvent;

public class AfterStartupEvent extends ApplicationEvent {
    public AfterStartupEvent(Object source) {
        super(source);
    }
}
