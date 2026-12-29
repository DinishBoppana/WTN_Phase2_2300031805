package com.upms.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.upms.core", "com.upms.common"})
public class CoreBusinessServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoreBusinessServiceApplication.class, args);
    }
}
