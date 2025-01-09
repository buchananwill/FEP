package com.futuredyme.ServiceLayers.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@Profile({"multiThreadBuild", "update-academic", "init"})
public class TaskExecutorConfig {


    @Bean
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8); // Initial pool size
        executor.setMaxPoolSize(12); // Maximum pool size
        executor.setQueueCapacity(500); // Queue capacity
        executor.setKeepAliveSeconds(7200); // Keep alive seconds for idle threads
        executor.setThreadNamePrefix("MyExecutor-");
        executor.setAwaitTerminationSeconds(7200);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAcceptTasksAfterContextClose(true);
        executor.setTaskDecorator(new SchemaContextDecorator());
        executor.initialize();
        return executor;
    }
}
