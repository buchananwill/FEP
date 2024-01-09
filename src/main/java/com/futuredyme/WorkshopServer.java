package com.futuredyme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
@Profile("update-workshop")
public class WorkshopServer {
    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(WorkshopServer.class);
        springApplication.setAdditionalProfiles("update-workshop");
        springApplication.run(args);
    }
}
