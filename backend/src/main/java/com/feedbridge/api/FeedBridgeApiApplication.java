package com.feedbridge.api;

import com.feedbridge.security.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(SecurityConfig.class)
public class FeedBridgeApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeedBridgeApiApplication.class, args);
    }
}
