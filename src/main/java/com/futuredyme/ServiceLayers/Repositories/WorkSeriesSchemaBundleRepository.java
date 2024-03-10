package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkSeriesSchemaBundleRepository extends JpaRepository<WorkSeriesSchemaBundle, Long> {
}