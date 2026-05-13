package com.fruitbox.fruit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async Configuration for Asynchronous Task Processing
 * 
 * Used for:
 * - Sending emails asynchronously
 * - Generating reports in background
 * - Sending notifications without blocking requests
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Configure thread pool for async task execution
     * 
     * Core threads: 5 (always running)
     * Max threads: 20 (under high load)
     * Queue size: 500 (pending tasks)
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("fb-async-");
        executor.initialize();
        return executor;
    }
}
