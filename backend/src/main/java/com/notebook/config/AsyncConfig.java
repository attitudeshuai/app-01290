package com.notebook.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 异步和定时任务配置
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {
}
