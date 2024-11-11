package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.Organization;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long>, JpaSpecificationExecutor<Organization> {
    Optional<Organization> findByName(String name);

    List<Organization> findByType_Name(String name);


    @EntityGraph(value = Organization.PASCAL_CASE)
    @Override
    @NotNull
    List<Organization> findAll(Specification<Organization> spec);

    @Override
    @NotNull
    @EntityGraph(value = Organization.PASCAL_CASE)
    List<Organization> findAllById(@NotNull Iterable<Long> longs);

    List<Organization> findByType_Id(Long id);

    @EntityGraph(value = Organization.PASCAL_CASE)
    @Query("SELECT o FROM Organization o WHERE o.id IN " +
            "(SELECT or.child.id FROM OrganizationRelationship or " +
            "GROUP BY or.child.id " +
            "HAVING COUNT(or.child.id) = 1)")
    List<Organization> findRootOrganizations();


}