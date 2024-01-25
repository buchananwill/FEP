package com.futuredyme.ServiceLayers.Inbound;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiFunction;


public class SessionManager<I, O> {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private final SessionFactory sessionFactory;

    public SessionManager(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public O get(I input, BiFunction<I, Session, O> function) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {

                O applied = function.apply(input, session);
                transaction.commit();
                return applied;
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                    logger.error(e.getMessage());
                }
            }
        }
        return null;
    }
}
