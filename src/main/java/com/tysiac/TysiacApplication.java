package com.tysiac;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

//Punkt startowy aplikacji Spring Boot
@SpringBootApplication
@ConfigurationPropertiesScan
public class TysiacApplication {

	public static void main(String[] args) {
		SpringApplication.run(TysiacApplication.class, args);
	}

}
