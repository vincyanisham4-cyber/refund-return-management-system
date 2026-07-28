package com.example.refundreturn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class RefundReturnManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(RefundReturnManagementApplication.class, args);
    }
}
