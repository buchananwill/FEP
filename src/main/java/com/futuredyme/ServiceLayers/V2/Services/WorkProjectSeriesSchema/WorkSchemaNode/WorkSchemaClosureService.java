package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkSchemaClosureService {

    private final WorkSchemaClosureRepository workSchemaClosureRepository;

    public WorkSchemaClosureService(WorkSchemaClosureRepository workSchemaClosureRepository) {
        this.workSchemaClosureRepository = workSchemaClosureRepository;
    }

    @Transactional
    public void deleteClosures(List<WorkSchemaClosure> closures) {
        workSchemaClosureRepository.deleteAllInBatch(closures);
        workSchemaClosureRepository.flush();
    }
}
