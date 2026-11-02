package com.safepath.kolkata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SafePathApplication {

    public static void main(String[] args) {
        SpringApplication.run(SafePathApplication.class, args);
    }
}
