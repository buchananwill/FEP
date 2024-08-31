package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkSchemaNodeBatchService extends AbstractBatchService<WorkSchemaNode, WorkSchemaNodeDto, Long> {

    private final WorkSchemaNodeService workSchemaNodeService;
    private final WorkSchemaClosureRepository workSchemaClosureRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkSchemaClosureService workSchemaClosureService;

    public WorkSchemaNodeBatchService(WorkSchemaNodeService workSchemaNodeService, WorkSchemaClosureRepository workSchemaClosureRepository, WorkSchemaNodeRepository workSchemaNodeRepository, WorkSchemaClosureService workSchemaClosureService) {
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaClosureRepository = workSchemaClosureRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workSchemaClosureService = workSchemaClosureService;
    }

    @Override
    protected AbstractBaseService<WorkSchemaNode, WorkSchemaNodeDto, Long> getAbstractBaseService() {
        return workSchemaNodeService;
    }

    @Override
    public void deleteEntitiesFromIdList(List<Long> parentOrChildIdList) {
        workSchemaClosureRepository.deleteByParent_IdInOrChild_IdIn(parentOrChildIdList, parentOrChildIdList);
        workSchemaClosureRepository.deleteByParent_IdIn(parentOrChildIdList);
        workSchemaClosureRepository.deleteByChild_IdIn(parentOrChildIdList);
        List<WorkSchemaClosure> byParentIdIn = workSchemaClosureRepository.findByParent_IdIn(parentOrChildIdList);
        List<WorkSchemaClosure> byChildIdIn = workSchemaClosureRepository.findByChild_IdIn(parentOrChildIdList);
        workSchemaClosureService.deleteClosures(byChildIdIn);
        workSchemaClosureService.deleteClosures(byParentIdIn);
        workSchemaClosureRepository.deleteAll(byChildIdIn);
        workSchemaClosureRepository.deleteAll(byParentIdIn);
        workSchemaClosureRepository.flush();
        workSchemaNodeRepository.deleteAllById(parentOrChildIdList);
        workSchemaNodeRepository.flush();
    }
}
