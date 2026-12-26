package com.monji.loveable;

import org.springframework.boot.SpringApplication;

public class TestLoveableApplication {

	public static void main(String[] args) {
		SpringApplication.from(LoveableApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
