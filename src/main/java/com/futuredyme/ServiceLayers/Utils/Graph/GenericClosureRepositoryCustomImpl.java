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
public class GenericClosureRepositoryCustomImpl<N, C> implements GenericClosureRepositoryCustom<N, C> {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<N> findNodesWithParentChild(Class<N> entityType, Class<?> closureEntityType) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<N> query = cb.createQuery(entityType);
        Root<N> root = query.from(entityType);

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
    public List<Long> findDescendantsOf(Class<N> entityType, Class<C> closureEntityType, Long parentId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<C> root = query.from(closureEntityType); // This represents the closure table

        CriteriaQuery<Long> whereParentIdIs = query.select(root.get("child").get("id"))
                .where(cb.equal(root.get("parent").get("id"), parentId));

        return entityManager.createQuery(whereParentIdIs).getResultList();
    }



}
