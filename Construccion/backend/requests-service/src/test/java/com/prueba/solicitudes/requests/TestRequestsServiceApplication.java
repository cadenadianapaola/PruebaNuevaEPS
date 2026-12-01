package com.prueba.solicitudes.requests;

import org.springframework.boot.SpringApplication;

public class TestRequestsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(RequestsServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
