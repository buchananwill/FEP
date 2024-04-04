package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkSeriesSchemaBundleRepository extends JpaRepository<WorkSeriesSchemaBundle, Long> {
}