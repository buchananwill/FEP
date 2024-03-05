package com.futuredyme.Data.Generic.Scheduling.Series.Bundle;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WorkSeriesBundleDeliveryRepository extends JpaRepository<WorkSeriesBundleDelivery, Long> {
    List<WorkSeriesBundleDelivery> findByParty_IdIn(Collection<Long> ids);
}