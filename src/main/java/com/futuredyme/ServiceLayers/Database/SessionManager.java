package com.futuredyme.ServiceLayers.Database;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Function;


public class SessionManager<O> {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private final SessionFactory sessionFactory;

    public SessionManager(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<O> getList(Function<Session, List<O>> function) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {

                List<O> applied = function.apply(session);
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

    public O get(Function<Session, O> function) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {

                O applied = function.apply(session);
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
