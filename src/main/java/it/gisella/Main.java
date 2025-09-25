package it.gisella;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@OpenAPIDefinition(
        info = @Info(
                title = "Order API",
                version = "1.0",
                description = "API per la gestione degli ordini"
        )
)

public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}