package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Controllers;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkProjectSeriesSchemaDto;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/custom/workProjectSeriesSchemas")
@Profile("update-academic")
public class WorkProjectSeriesSchemaController {
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public WorkProjectSeriesSchemaController(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @GetMapping
    @Transactional
    public ResponseEntity<List<WorkProjectSeriesSchemaDto>> getAll() {
        List<WorkProjectSeriesSchema> entities = workProjectSeriesSchemaRepository.findAll();
        List<WorkProjectSeriesSchemaDto> list = entities.stream().map(WorkProjectSeriesSchemaDto::extract).toList();
        return ResponseEntity.ok(list);
    }
}
