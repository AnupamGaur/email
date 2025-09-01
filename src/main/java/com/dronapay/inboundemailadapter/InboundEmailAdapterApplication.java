package com.dronapay.inboundemailadapter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
@EnableScheduling
public class InboundEmailAdapterApplication {
	public static void main(String[] args) {
		SpringApplication.run(InboundEmailAdapterApplication.class, args);
	}

}
