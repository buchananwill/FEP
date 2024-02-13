package com.futuredyme;

import com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean.TerminateBean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
@Profile("assign")
public class ScheduleAssignerApp {
    public static void main(String[] args) {
        SpringApplication applicationContext = new  SpringApplication(ScheduleAssignerApp.class);


        ConfigurableApplicationContext runningApp = applicationContext.run(args);

        runningApp.getBean(TerminateBean.class);

        runningApp.close();

    }
}
