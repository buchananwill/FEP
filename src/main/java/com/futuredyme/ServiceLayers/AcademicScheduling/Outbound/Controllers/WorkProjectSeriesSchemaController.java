package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Controllers;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.WorkProjectSeriesSchemaDto;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
    public ResponseEntity<Page<WorkProjectSeriesSchemaDto>> getAll(@PageableDefault(size = 10)Pageable pageable) {
        Page<WorkProjectSeriesSchema> entities = workProjectSeriesSchemaRepository.findAll(pageable);
        Page<WorkProjectSeriesSchemaDto> list = entities.map(WorkProjectSeriesSchemaDto::extract);
        return ResponseEntity.ok(list);
    }
}
