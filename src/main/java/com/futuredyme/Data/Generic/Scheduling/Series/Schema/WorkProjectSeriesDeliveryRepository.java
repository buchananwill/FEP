package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WorkProjectSeriesDeliveryRepository extends JpaRepository<WorkProjectSeriesDelivery, Long> {
    List<WorkProjectSeriesDelivery> findByParty_IdIn(Collection<Long> ids);
}