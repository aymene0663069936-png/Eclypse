package com.eclypse.eclypse_game;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class EclypseGameApplication {
    public static void main(String[] args) {
        SpringApplication.run(EclypseGameApplication.class, args);
    }
}