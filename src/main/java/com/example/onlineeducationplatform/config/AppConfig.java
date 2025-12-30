package com.example.onlineeducationplatform.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan(basePackages = {
        "com.example.onlineeducationplatform.service"
})
@Import({
        MyBatisConfig.class,
        WebMvcConfig.class
})
public class AppConfig {
    // 空类，主要用于组件扫描
}