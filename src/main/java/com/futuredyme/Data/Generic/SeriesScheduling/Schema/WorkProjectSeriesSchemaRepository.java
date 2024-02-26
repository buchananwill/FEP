package com.futuredyme.Data.Generic.SeriesScheduling.Schema;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.UUID;


public interface WorkProjectSeriesSchemaRepository extends JpaRepository<WorkProjectSeriesSchema, UUID> {
    @Query("select w from WorkProjectSeriesSchema w where w.name in ?1")
    List<WorkProjectSeriesSchema> findByNameIn(Collection<String> names);


}