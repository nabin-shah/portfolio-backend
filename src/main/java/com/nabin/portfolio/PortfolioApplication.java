package com.nabin.portfolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point for the Portfolio Spring Boot application.
 *
 * @EnableAsync enables Spring's asynchronous method execution so that
 * email notifications (sent via @Async methods in EmailService) run on
 * a separate thread pool without blocking the HTTP response.
 */
@SpringBootApplication
@EnableAsync
public class PortfolioApplication {

	public static void main(String[] args) {
		SpringApplication.run(PortfolioApplication.class, args);
	}

}
