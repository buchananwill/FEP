package com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@Profile("multiThreadBuild")
public class TaskExecutorConfig {


    @Bean
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4); // Initial pool size
        executor.setMaxPoolSize(10); // Maximum pool size
        executor.setQueueCapacity(500); // Queue capacity
        executor.setKeepAliveSeconds(600); // Keep alive seconds for idle threads
        executor.setThreadNamePrefix("MyExecutor-");
//        executor.setAwaitTerminationSeconds(1200);
//        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.initialize();
        return executor;
    }
}
