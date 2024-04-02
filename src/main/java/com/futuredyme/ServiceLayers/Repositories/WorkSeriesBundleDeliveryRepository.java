package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WorkSeriesBundleDeliveryRepository extends JpaRepository<WorkSeriesBundleAssignment, Long> {
    List<WorkSeriesBundleAssignment> findByParty_IdIn(Collection<Long> ids);
}