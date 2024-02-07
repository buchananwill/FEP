package com.futuredyme.ServiceLayers.Database.Hibernate;

import org.hibernate.Session;

import java.util.List;

public class Create {
    public static void persistEntityList(Session session, List<?> listOfEntities) {
        for (Object element : listOfEntities) {
            session.persist(element);
        }
    }
}
