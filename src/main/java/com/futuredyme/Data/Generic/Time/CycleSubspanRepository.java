package com.futuredyme.Data.Generic.Time;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CycleSubspanRepository extends JpaRepository<CycleSubspan, Long> {
    List<CycleSubspan> findByParentCycle_Id(Long id);
}