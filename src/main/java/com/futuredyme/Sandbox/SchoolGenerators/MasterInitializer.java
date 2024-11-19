package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init.InitDataPipelineService;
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
    private final static Long INIT_TEMPLATE_TARGET = Long.parseLong(System.getenv("init_template_target"));

    private static final Logger logger = LoggerFactory.getLogger(MasterInitializer.class);

    private final ApplicationContext applicationContext;
    private final InitDataPipelineService initDataPipelineService;


    public MasterInitializer(
            ApplicationContext applicationContext,
            InitDataPipelineService initDataPipelineService) {
        this.applicationContext = applicationContext;
        this.initDataPipelineService = initDataPipelineService;
    }

    public void init() {
        if (SCHEMA_NAME != null) {
            SchemaContextHolder.setSchema(SCHEMA_NAME);
        }
        initDataPipelineService.processInitialization(INIT_TEMPLATE_TARGET);
    }

    @Override
    public void onApplicationEvent(@NotNull ContextRefreshedEvent event) {
        if (event.getApplicationContext().equals(applicationContext)) {
            this.init();
        }
    }
}
