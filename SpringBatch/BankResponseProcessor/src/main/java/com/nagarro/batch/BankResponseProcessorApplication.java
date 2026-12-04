package com.nagarro.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"com.nagarro.jpa"})
@EnableJpaRepositories(basePackages = {"com.nagarro.jpa"})
public class BankResponseProcessorApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankResponseProcessorApplication.class, args);
	}

}
