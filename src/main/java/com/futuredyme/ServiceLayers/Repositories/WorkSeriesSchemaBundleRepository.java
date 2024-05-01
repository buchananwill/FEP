package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface WorkSeriesSchemaBundleRepository extends JpaRepository<WorkSeriesSchemaBundle, UUID>, JpaSpecificationExecutor<WorkSeriesSchemaBundle> {
}