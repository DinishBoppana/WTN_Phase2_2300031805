package com.upms.placement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.upms.placement", "com.upms.common"})
public class PlacementServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PlacementServiceApplication.class, args);
    }
}
