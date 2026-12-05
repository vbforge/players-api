package com.vbforge.playersapi;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "players-api",
                description = "documentation-api (SWAGGER-UI): players data service",
                version = "v1.0",
                contact = @Contact(
                        name = "vbforge",
                        email = "vbforge@gmail.com",
                        url = "https://github.com/vbforge"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://github.com/vbforge"
                )
        ),
        externalDocs = @ExternalDocumentation(
                description = "SpringBoot Players Management Documentation (players, leagues, countries, clubs)",
                url = "https://github.com/vbforge"
        )
)
public class PlayersApiApp {

    public static void main(String[] args) {
        SpringApplication.run(PlayersApiApp.class, args);
    }

}
