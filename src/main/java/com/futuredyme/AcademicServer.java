package com.futuredyme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableAsync;

import static com.futuredyme.AcademicServer.UPDATE_ACADEMIC;

@SpringBootApplication
@Profile(UPDATE_ACADEMIC)
@ComponentScan(basePackages = {"com.futuredyme", "org.javatozod"})
@EnableAsync
public class AcademicServer {
    public static final String UPDATE_ACADEMIC = "update-academic";

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(AcademicServer.class);
        springApplication.setAdditionalProfiles(UPDATE_ACADEMIC);
        springApplication.run(args);
    }
}
