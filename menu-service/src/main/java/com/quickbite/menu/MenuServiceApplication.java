package com.quickbite.menu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.quickbite")
@EnableFeignClients
public class MenuServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MenuServiceApplication.class, args); }
}
