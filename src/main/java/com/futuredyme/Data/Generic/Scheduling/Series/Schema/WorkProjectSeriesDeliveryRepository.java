package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WorkProjectSeriesDeliveryRepository extends JpaRepository<WorkSeriesBundleDelivery, Long> {
    List<WorkSeriesBundleDelivery> findByParty_IdIn(Collection<Long> ids);
}