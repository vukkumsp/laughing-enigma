package com.laughingenigma.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

@EnableAsync
@Configuration
public class AsyncConfiguration {

    @Bean("emailExecutor")
    public Executor emailExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    @Bean
    public Semaphore emailSemaphore() {
        return new Semaphore(10);
    }

    @Bean
    public Semaphore emailAdmissionSemaphore() {
        return new Semaphore(20);
    }
}
