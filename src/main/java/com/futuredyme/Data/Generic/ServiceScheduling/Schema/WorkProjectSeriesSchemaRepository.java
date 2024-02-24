package com.futuredyme.Data.Generic.ServiceScheduling.Schema;

import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkProjectSeriesSchemaDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.UUID;


public interface WorkProjectSeriesSchemaRepository extends JpaRepository<WorkProjectSeriesSchema, UUID> {


}