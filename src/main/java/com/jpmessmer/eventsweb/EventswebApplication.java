package com.jpmessmer.eventsweb;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@OpenAPIDefinition(
		info = @Info(
				title = "Events API",
				version = "1.0",
				description = "API documentation for the Events Web application"
		)
)
@SpringBootApplication
public class EventswebApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventswebApplication.class, args);
	}

}
