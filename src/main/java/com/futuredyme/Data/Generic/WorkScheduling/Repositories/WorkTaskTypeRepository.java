package com.futuredyme.Data.Generic.WorkScheduling.Repositories;

import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;


public interface WorkTaskTypeRepository extends JpaRepository<WorkTaskType, Long> {
    List<WorkTaskType> findByIdIn(Collection<Long> ids);
}