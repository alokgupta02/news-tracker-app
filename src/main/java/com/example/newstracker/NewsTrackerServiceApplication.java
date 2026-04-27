package com.example.newstracker;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@EnableJpaAuditing
public class NewsTrackerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NewsTrackerServiceApplication.class, args);
    }

    @Bean
    public ApplicationRunner startupInfo(Environment env) {
        return args -> {
            String port = env.getProperty("server.port", "8080");
            System.out.println("╔══════════════════════════════════════════════════════╗");
            System.out.println("🚀  NewsTracker Service started successfully");
            System.out.println("╠══════════════════════════════════════════════════════╣");
            System.out.println("║  Base URL   : http://localhost:" + port);
            System.out.println("║  Swagger UI : http://localhost:" + port + "/swagger-ui.html");
            System.out.println("║  H2 Console : http://localhost:" + port + "/h2-console");
            System.out.println("║  Health     : http://localhost:" + port + "/actuator/health");
            System.out.println("╚══════════════════════════════════════════════════════╝");
        };
    }
}
