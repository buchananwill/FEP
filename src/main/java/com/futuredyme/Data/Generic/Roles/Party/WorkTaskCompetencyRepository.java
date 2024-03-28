package com.futuredyme.Data.Generic.Roles.Party;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkTaskCompetencyRepository extends JpaRepository<WorkTaskCompetency, Long>, JpaSpecificationExecutor<WorkTaskCompetency> {
}