package com.smarteats.user.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    private final AppProperties appProperties;

    AppConfig(AppProperties appProperties){
        this.appProperties = appProperties;
    }

    @PostConstruct
    public void printConfig(){
        System.out.println("JWT expiry: " + appProperties.getJwt().getExpirationMs() + "ms");
        System.out.println("Default page size: " + appProperties.getPagination().getDefaultPageSize());
    }



    // Register a bean manually — useful for third-party classes you can't annotate
    @Bean
    public String appName(){
        return "SmartEats User Service";
    }
}
