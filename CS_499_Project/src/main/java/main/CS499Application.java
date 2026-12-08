package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//Starts the CS499 REST API on http://localhost:8080
@SpringBootApplication
public class CS499Application {
    //Starts Spring Boot, which creates the services and controllers and opens port 8080
    public static void main(String[] args) {
        SpringApplication.run(CS499Application.class, args);
    }
}
