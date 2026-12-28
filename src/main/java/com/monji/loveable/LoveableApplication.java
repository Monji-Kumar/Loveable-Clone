package com.monji.loveable;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LoveableApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoveableApplication.class, args);
	}

}
