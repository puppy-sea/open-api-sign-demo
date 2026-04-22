package com.example.openapi.demo;

import com.example.openapi.demo.config.OpenApiSecurityProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(OpenApiSecurityProperties.class)
public class OpenApiSignDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenApiSignDemoApplication.class, args);
    }
}
