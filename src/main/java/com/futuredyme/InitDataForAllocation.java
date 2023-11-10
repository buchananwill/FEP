package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Spring.Beans.TerminateBean;
import com.futuredyme.Spring.MyApplication;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class InitDataForAllocation {
    public static void main(String[] args) {
        SpringApplication applicationContext = new  SpringApplication(InitDataForAllocation.class);
        applicationContext.setAdditionalProfiles("init");

        ConfigurableApplicationContext runningApp = applicationContext.run(args);

        runningApp.getBean(TerminateBean.class);

        runningApp.close();

    }
}
