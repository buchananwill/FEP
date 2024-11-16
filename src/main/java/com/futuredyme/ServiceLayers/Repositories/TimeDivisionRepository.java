package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.TimeDivision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TimeDivisionRepository extends JpaRepository<TimeDivision, Long>, JpaSpecificationExecutor<TimeDivision> {
    Optional<TimeDivision> findByInstant(LocalTime instant);

    List<TimeDivision> findByInstantIn(Collection<LocalTime> instants);
}