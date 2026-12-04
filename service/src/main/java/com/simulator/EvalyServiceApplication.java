package com.simulator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EvalyServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvalyServiceApplication.class, args);
    }
}
