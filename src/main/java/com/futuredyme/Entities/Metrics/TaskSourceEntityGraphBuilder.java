package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.TaskSourceVisitor;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.Collection;
import java.util.Map;

public class TaskSourceEntityGraphBuilder extends TaskSourceMetricVisitor implements TaskSourceVisitor {

    private final Map<String, TaskSourceEntity> orgIdNodeIdMap;

    public TaskSourceEntityGraphBuilder(TaskSourceToMetricEntityConvertor taskSourceToMetricEntityConvertor) {
        super(taskSourceToMetricEntityConvertor.idToEntitiesMapper, taskSourceToMetricEntityConvertor.organization);
        this.orgIdNodeIdMap = taskSourceToMetricEntityConvertor.getOrgIdNodeIdMap();
    }

    @Override
    protected Map<String, TaskSourceEntity> getOrgIdNodeIdMap() {
        return orgIdNodeIdMap;
    }

    @Override
    public void visitCarouselNode(CarouselSchemaNodeFactory carouselSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        processParentNode(carouselSchemaNodeFactory, childNodes);
    }

    private void processParentNode(WorkSchemaNodeTaskSource carouselSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        TaskSourceEntity parent = getTaskSourceEntity(carouselSchemaNodeFactory);
        childNodes.forEach(node -> {
            node.accept(this);
            getTaskSourceEntity(node).getClosureManager().attachToParent(parent);
        });
    }

    private TaskSourceEntity getTaskSourceEntity(WorkSchemaNodeTaskSource carouselSchemaNodeFactory) {
        WorkSchemaNode workSchemaNode = getWorkSchemaNode(carouselSchemaNodeFactory);
        String orgWsnConcatId = getOrgWsnConcatId(workSchemaNode);
        return getOrgIdNodeIdMap().get(orgWsnConcatId);
    }

    @Override
    public void visitSerialNode(SerialSchemaNodeFactory serialSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes) {
        processParentNode(serialSchemaNodeFactory, childNodes);
    }

    @Override
    public void visitLeafNode(WorkProjectSeriesFactory workProjectSeriesFactory) {

    }
}
