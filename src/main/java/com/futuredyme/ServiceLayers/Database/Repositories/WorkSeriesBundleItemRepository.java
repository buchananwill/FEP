package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface WorkSeriesBundleItemRepository extends JpaRepository<WorkSeriesBundleItem, Long> {
    List<WorkSeriesBundleItem> findByWorkProjectSeriesSchemaIn(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas);

    List<WorkSeriesBundleItem> findByWorkProjectSeriesSchema_Id(UUID id);

    List<WorkSeriesBundleItem> findByWorkProjectSeriesSchema_IdIn(Collection<UUID> ids);

    List<WorkSeriesBundleItem> findByWorkSeriesSchemaBundle_IdIn(Collection<Long> ids);

}