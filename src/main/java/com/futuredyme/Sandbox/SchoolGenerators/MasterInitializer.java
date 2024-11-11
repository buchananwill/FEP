package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;


@Component
@Profile("init")
public class MasterInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private final static String SCHEMA_NAME = System.getenv("SCHEMA_NAME");

    private static final Logger logger = LoggerFactory.getLogger(MasterInitializer.class);

    private final ApplicationContext applicationContext;
    private final SandboxFiller sandboxFiller;

    public MasterInitializer(
            ApplicationContext applicationContext,
            SandboxFiller sandboxFiller) {
        this.applicationContext = applicationContext;
        this.sandboxFiller = sandboxFiller;
    }

    public void init() {
        if (SCHEMA_NAME != null) {
            SchemaContextHolder.setSchema(SCHEMA_NAME);
        }
        sandboxFiller.run();
    }

    @Override
    public void onApplicationEvent(@NotNull ContextRefreshedEvent event) {
        if (event.getApplicationContext().equals(applicationContext)) {
            this.init();
        }
    }
}
