package com.uracle.emsapbc.base;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

@Configuration
public class SchedulerConfig implements SchedulingConfigurer{
	
	
    @Value("${task.threadpool.size}")
    private int POOL_SIZE;
	
	@Override
	public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
		
		ThreadPoolTaskScheduler threadpoolTaskScheduler = new ThreadPoolTaskScheduler();
		
		threadpoolTaskScheduler.setPoolSize(POOL_SIZE);
		threadpoolTaskScheduler.setThreadNamePrefix("umsThread");
		threadpoolTaskScheduler.initialize();
		
		taskRegistrar.setTaskScheduler(threadpoolTaskScheduler);
		
	}
}

