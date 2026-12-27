package com.krikbuzz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {
        UserDetailsServiceAutoConfiguration.class
})
@EnableScheduling
public class KrikbuzzApplication {
    public static void main(String[] args) {
        SpringApplication.run(KrikbuzzApplication.class, args);
    }
}
