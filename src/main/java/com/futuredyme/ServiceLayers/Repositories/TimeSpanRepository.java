package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.TimeSpan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TimeSpanRepository extends JpaRepository<TimeSpan, Long>, JpaSpecificationExecutor<TimeSpan> {
}