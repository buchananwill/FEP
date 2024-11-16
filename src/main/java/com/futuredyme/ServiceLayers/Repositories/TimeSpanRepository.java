package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.TimeDivision;
import com.futuredyme.Entities.Time.TimeSpan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface TimeSpanRepository extends JpaRepository<TimeSpan, Long>, JpaSpecificationExecutor<TimeSpan> {
    List<TimeSpan> findByStartTimeDivisionIn(Collection<TimeDivision> startTimeDivisions);
}