package com.paymentplatform.aiops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.paymentplatform"})
public class AiOpsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiOpsServiceApplication.class, args);
    }
}
