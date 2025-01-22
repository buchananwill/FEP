package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.FactoryMetricManager;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.TaskSourceVisitor;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class TaskSourceToMetricEntityConvertor extends TaskSourceMetricVisitor implements TaskSourceVisitor {

    private final BuildMetric buildMetric;
    private final Map<String, TaskSourceEntity> orgIdNodeIdMap = new HashMap<>();
    private final BiConsumer<WorkSchemaNodeTaskSource, TaskSourceEntity> activeTaskSourceAndEntityConsumer;

    public TaskSourceToMetricEntityConvertor(Organization organization, IdToEntitiesMapper idToEntitiesMapper, BuildMetric buildMetric, BiConsumer<WorkSchemaNodeTaskSource, TaskSourceEntity> activeTaskSourceAndEntityConsumer) {
        super(idToEntitiesMapper, organization);
        this.buildMetric = buildMetric;
        this.activeTaskSourceAndEntityConsumer = activeTaskSourceAndEntityConsumer;
    }

    /**
     * TODO: How do we visit this node and create an entity, without necessarily knowing the containing box, i.e. Organization?
     * Do we allow null for organization?
     * Or do we somehow leave a memo to check later that the organization has been added?
     * */
    @Override
    public void visitCarouselNode(CarouselSchemaNodeFactory carouselSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        createTaskSourceEntity(carouselSchemaNodeFactory);
        childNodes.forEach(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.accept(this));
    }

    @Override
    public void visitSerialNode(SerialSchemaNodeFactory serialSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        createTaskSourceEntity(serialSchemaNodeFactory);
        childNodes.forEach(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.accept(this));
    }

    @Override
    public void visitLeafNode(WorkProjectFactory workProjectFactory) {
        TaskSourceEntity taskSourceEntity = createTaskSourceEntity(workProjectFactory);
        FactoryMetricManager factoryMetricManager = workProjectFactory.getFactoryMetricManager();
        factoryMetricManager.extractCycleSubspanGroupMetrics(taskSourceEntity, idToEntitiesMapper);
    }

    private TaskSourceEntity createTaskSourceEntity(WorkSchemaNodeTaskSource workSchemaNodeTaskSource) {
        WorkSchemaNode workSchemaNode = getWorkSchemaNode(workSchemaNodeTaskSource);
        TaskSourceEntity taskSourceEntity = new TaskSourceEntity(buildMetric, organization, workSchemaNode);
        orgIdNodeIdMap.put(getOrgWsnConcatId(workSchemaNode), taskSourceEntity);
        activeTaskSourceAndEntityConsumer.accept(workSchemaNodeTaskSource, taskSourceEntity);
        return taskSourceEntity;
    }

    @Override
    protected Map<String, TaskSourceEntity> getOrgIdNodeIdMap() {
        return orgIdNodeIdMap;
    }
}
