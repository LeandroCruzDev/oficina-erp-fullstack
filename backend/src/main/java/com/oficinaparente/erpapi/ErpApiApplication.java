package com.oficinaparente.erpapi;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class ErpApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ErpApiApplication.class, args);
	}

}
