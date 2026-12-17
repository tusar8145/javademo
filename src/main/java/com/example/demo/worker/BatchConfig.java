package com.example.demo.worker;

import org.springframework.boot.batch.autoconfigure.BatchTaskExecutor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class BatchConfig {

    // Eta thakle jobOperator.start() job ke background thread e chalay,
    // ar sathe sathe return kore. Na thakle request job sesh howa porjonto atke thakto.
    @Bean
    @BatchTaskExecutor
    public TaskExecutor batchTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);      // ekshathe max 2ta job cholbe, baki gulo line e wait korbe
        executor.setMaxPoolSize(2);
        executor.setThreadNamePrefix("worker-");
        return executor;
    }
}
