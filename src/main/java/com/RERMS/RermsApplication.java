package com.RERMS;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RermsApplication {

	public static void main(String[] args) {
		SpringApplication.run(RermsApplication.class, args);
	}

}
