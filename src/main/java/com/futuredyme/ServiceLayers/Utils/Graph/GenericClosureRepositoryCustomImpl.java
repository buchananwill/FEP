package com.futuredyme.ServiceLayers.Utils.Graph;


import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional(readOnly = true)
public class GenericClosureRepositoryCustomImpl<T> implements GenericClosureRepositoryCustom<T> {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<T> findNodesWithParentChild(Class<T> entityType, Class<?> closureEntityType) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(entityType);
        Root<T> root = query.from(entityType);

        // Subquery for nodes with exactly one parent
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<?> subRoot = subquery.from(closureEntityType);  // Use closure entity type
        subquery.select(subRoot.get("child").get("id"))
                .groupBy(subRoot.get("child").get("id"))
                .having(cb.equal(cb.count(subRoot.get("child").get("id")), 1));

        // Main query
        query.select(root)
                .where(root.get("id").in(subquery));

        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public List<T> findDescendantsOf(Class<T> entityType, Class<?> closureEntityType, Long parentId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(entityType);
        Root<T> root = query.from(entityType); // This represents the "wsn" table

        // Subquery to select child nodes of the parent
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<?> subRoot = subquery.from(closureEntityType); // This represents the "wsc" table
        subquery.select(subRoot.get("child").get("id"))  // Select child_id
                .where(cb.equal(subRoot.get("parent").get("id"), parentId)); // Where parent_id = {PARENT_ID}

        // Main query selecting nodes where id is in the subquery
        query.select(root)
                .where(root.get("id").in(subquery)); // Where wsn.id in subquery results

        return entityManager.createQuery(query).getResultList();
    }



}
