package com.notifications.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class NotificationAsyncConfiguration {

    private final Integer batchSize;

    public NotificationAsyncConfiguration( @Value("${notifications.processing.batch-size}") Integer batchSize){
        this.batchSize = batchSize;
    }

    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(batchSize);
        executor.setMaxPoolSize(batchSize);
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("notification-worker-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);

        executor.initialize();

        return executor;
    }
}
