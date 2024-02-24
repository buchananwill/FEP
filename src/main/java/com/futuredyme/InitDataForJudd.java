package com.futuredyme;

import com.futuredyme.ServiceLayers.Database.Hibernate.UpdateBean.TerminateBean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;

@SpringBootApplication(scanBasePackages = "com.futuredyme")
@Profile("init-judd")

public class InitDataForJudd {
    public static void main(String[] args) {
        SpringApplication applicationContext = new  SpringApplication(InitDataForJudd.class);
//        applicationContext.setAdditionalProfiles("init");

        ConfigurableApplicationContext runningApp = applicationContext.run(args);

        runningApp.getBean(TerminateBean.class);

        runningApp.close();

    }
}
