package com.bulcartech.web;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class WebApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebApplication.class, args);

		

	}

	/* @Bean
    public CommandLineRunner generateHash(PasswordEncoder passwordEncoder) {
        return args -> {
            String rawPassword = "123";
            String hash = passwordEncoder.encode(rawPassword);
            
            System.out.println("----------------------------------------");
            System.out.println("HASH PARA '123': " + hash);
            System.out.println("----------------------------------------");
        };
    } */

}
