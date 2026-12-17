package com.quickchaat.menu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication(scanBasePackages = "com.quickchaat")
@EnableFeignClients
@EnableCaching
public class MenuServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MenuServiceApplication.class, args); }
}
