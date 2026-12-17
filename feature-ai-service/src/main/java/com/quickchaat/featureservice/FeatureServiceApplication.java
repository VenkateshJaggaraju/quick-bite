package com.quickchaat.featureservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Import;
import com.quickchaat.common.common.SecurityConfig;
import com.quickchaat.common.common.JwtDecoderConfig;

@SpringBootApplication
@EnableDiscoveryClient
@Import({SecurityConfig.class, JwtDecoderConfig.class})
public class FeatureServiceApplication {
    public static void main(String[] args) { SpringApplication.run(FeatureServiceApplication.class, args); }
}
