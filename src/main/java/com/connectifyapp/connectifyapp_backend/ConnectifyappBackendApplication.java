package com.connectifyapp.connectifyapp_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ConnectifyappBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConnectifyappBackendApplication.class, args);
	}

}
