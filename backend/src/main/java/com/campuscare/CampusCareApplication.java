package com.campuscare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the CampusCare Spring Boot application.
 * @EnableScheduling enables automatic SLA escalation of overdue complaints.
 */
@SpringBootApplication
@EnableScheduling
public class CampusCareApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusCareApplication.class, args);
    }
}
