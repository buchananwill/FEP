package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.GenericData.PhysicalEntities.Party.Person;

import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import jdk.jshell.execution.Util;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RmUserGenerator {
    private final SessionFactory sessionFactory;


    public RmUserGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void run() {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        try (Session session = sessionFactory.openSession()) {
            List<Person> people = Utils.generatePersons(10, randomNameGenerator);
            people.forEach(session::persist);
            ServiceCategory serviceCategory = new ServiceCategory.Builder()
                    .setName("Bicycles")
                    .setKnowledgeDomainDescriptor("Expertise Type")
                    .setKnowledgeLevelDescriptor("Mastery")
                    .build();
            session.persist(serviceCategory);
            people.stream().map(person -> new UserRole(serviceCategory, person)).forEach(session::persist);
        }
    }

}
