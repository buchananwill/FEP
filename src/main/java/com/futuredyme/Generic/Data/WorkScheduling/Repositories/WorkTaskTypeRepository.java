package com.futuredyme.Generic.Data.WorkScheduling.Repositories;

import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTaskType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;


public interface WorkTaskTypeRepository extends JpaRepository<WorkTaskType, Long> {
    List<WorkTaskType> findByIdIn(Collection<Long> ids);
}