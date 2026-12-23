package com.ticketfy;

import org.springframework.boot.SpringApplication;

public class TestTicketfyApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(TicketfyApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
