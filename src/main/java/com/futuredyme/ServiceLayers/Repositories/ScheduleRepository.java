package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Calendar.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
}