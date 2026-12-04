package com.simulator;

import org.springframework.boot.SpringApplication;

public class TestEvalyServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(EvalyServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
