package com.futuredyme.Data.Generic.Scheduling.Work.Repositories;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


public interface WorkTaskTypeRepository extends JpaRepository<WorkTaskType, Long> {
    List<WorkTaskType> findByIdIn(Collection<Long> ids);

    @Override
    Optional<WorkTaskType> findById(Long aLong);
}