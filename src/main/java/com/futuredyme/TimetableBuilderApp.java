package com.futuredyme;

import com.futuredyme.ServiceLayers.Beans.TerminateBean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
@Profile("build")
public class TimetableBuilderApp {
    public static void main(String[] args) {
        SpringApplication applicationContext = new  SpringApplication(TimetableBuilderApp.class);
//        applicationContext.setAdditionalProfiles("build");

        ConfigurableApplicationContext runningApp = applicationContext.run(args);

        runningApp.getBean(TerminateBean.class);

        runningApp.close();

    }
}
