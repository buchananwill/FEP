package com.futuredyme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
@Profile("update-academic")
public class AcademicServer {
    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(AcademicServer.class);
        springApplication.setAdditionalProfiles("update-academic");
        springApplication.run(args);
    }
}
