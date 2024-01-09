package com.futuredyme.Inheritance;

import com.futuredyme.ServiceLayers.Beans.HibernateDataUpdateConfig;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;

import java.util.List;

public class TestRetrieve {

    private final SessionFactory sessionFactory = new HibernateDataUpdateConfig().sessionFactory();

    public static void main(String[] args) {
        TestRetrieve test = new TestRetrieve();
        test.runNestedEntityTest();
    }

    private void runReferencingEntityTest() {
        try (Session session = sessionFactory.openSession()) {
            RootGraph<ReferencingEachSubEntity> entityGraph = session.createEntityGraph(ReferencingEachSubEntity.class, ReferencingEachSubEntity.FULL_FETCH);
            List<ReferencingEachSubEntity> fromReferencingEachSubEntity = session.createSelectionQuery("from ReferencingEachSubEntity ", ReferencingEachSubEntity.class)
                    .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                    .getResultList();
            for (ReferencingSuperEntity subEntity : fromReferencingEachSubEntity) {
                System.out.println(subEntity.getId() + ": " + subEntity.getData());
            }
        }
    }

    private void runNestedEntityTest() {
        try {
            sessionFactory.inTransaction(session -> {
                RootGraph<NestedEntity> entityGraph = session.createEntityGraph(NestedEntity.class, NestedEntity.FULL_FETCH);
                List<NestedEntity> fromNestedEntity = session.createSelectionQuery("from NestedEntity ", NestedEntity.class)
                        .setEntityGraph(entityGraph, GraphSemantic.LOAD)
                        .getResultList();

                System.out.println("Nested Entities: " + fromNestedEntity.size());
                for (NestedEntity nestedEntity : fromNestedEntity) {
                    System.out.println("Entity ID: " + nestedEntity.getId());
                    System.out.println("References: ");
                    ReferencingEachSubEntity firstNesting = nestedEntity.getFirstNesting();
                    ReferencingEachSubEntity secondNesting = nestedEntity.getSecondNesting();
                    System.out.println(firstNesting.getId() + ": " + firstNesting.getData());
                    System.out.println(secondNesting.getId() + ": " + secondNesting.getData());
                }
            });
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);
        }
    }

}
