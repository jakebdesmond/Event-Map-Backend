package com.desmond.mapeventsapp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.task.DelegatingSecurityContextAsyncTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig
{
    public static final String DELEGATING_SECURITY_CONTEXT_ASYNC_TASK_EXECUTOR = "delegatingSecurityContextAsyncTaskExecutor";
    public static final String THREAD_POOL_TASK_EXECUTOR = "threadPoolTaskExecutor";

    // default task executor
    @Bean(THREAD_POOL_TASK_EXECUTOR)
    public Executor threadPoolTaskExecutor()
    {
        return new ThreadPoolTaskExecutor();
    }

    // create a Task Executor that will propagate the master thread's Security Context to child threads
    @Bean(DELEGATING_SECURITY_CONTEXT_ASYNC_TASK_EXECUTOR)
    public Executor delegatingSecurityContextAsyncTaskExecutor(ThreadPoolTaskExecutor threadPoolTaskExecutor)
    {
        return new DelegatingSecurityContextAsyncTaskExecutor(threadPoolTaskExecutor);
    }
}
