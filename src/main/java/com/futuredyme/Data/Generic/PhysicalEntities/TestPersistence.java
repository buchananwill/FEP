package com.futuredyme.Data.Generic.PhysicalEntities;

import org.hibernate.Session;

import java.util.List;

public class TestPersistence {
    public static void main(String[] args) {



    }

    public static void persistEntityList(Session session, List<?> listOfEntities) {
        for (Object element : listOfEntities) {
            session.persist(element);
        }
    }
    public static void mergeEntitySource(Session session, List<?> listOfEntities) {
        for (Object element : listOfEntities) {
            session.merge(element);
        }
    }
}
