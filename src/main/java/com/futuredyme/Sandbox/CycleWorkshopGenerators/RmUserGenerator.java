package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.GenericData.PhysicalEntities.Party.Person;

import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import jdk.jshell.execution.Util;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class RmUserGenerator implements Consumer<Session> {

    @Bean
    public static RmUserGenerator getRmUserGenerator() {
        return new RmUserGenerator();
    }

    public RmUserGenerator() {
    }

    @Override
    public void accept(Session session) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();
        List<Person> people = Utils.generatePersons(10, randomNameGenerator);
        people.forEach(session::persist);
        ServiceCategory serviceCategory = new ServiceCategory.Builder()
                .setName("Bicycles")
                .setKnowledgeDomainDescriptor("Expertise Type")
                .setKnowledgeLevelDescriptor("Mastery")
                .build();
        session.persist(serviceCategory);
        people.stream().map(person -> new UserRole(serviceCategory, person).setName("Customer - " + person.getPersonalAndFamilyNames())).forEach(session::persist);
    }
}
