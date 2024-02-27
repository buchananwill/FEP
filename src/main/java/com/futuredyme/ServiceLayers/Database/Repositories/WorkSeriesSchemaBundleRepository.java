package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkSeriesSchemaBundleRepository extends JpaRepository<WorkSeriesSchemaBundle, Long> {
}