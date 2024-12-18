package com.futuredyme.Scheduling.TaskSources.Comparators;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.traverse.BreadthFirstIterator;
import org.jgrapht.traverse.TopologicalOrderIterator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrganizationHierarchyQueryHandlerImpl implements OrganizationHierarchyQueryHandler {

    private final Graph<Long, DefaultEdge> organizationGraph = new DefaultDirectedGraph<>(DefaultEdge.class);

    private Map<Long, Integer> topologicalOrderMap = null;

    private Map<Long, Integer> networkSizeMap = new HashMap<>();

    private List<Long> topologicalOrder = null;

    public OrganizationHierarchyQueryHandlerImpl(GraphDto<OrganizationWorkPlanDto> organizationDtoGraphDto) {
        initializeGraph(organizationDtoGraphDto);
    }

    private void initializeGraph(GraphDto<OrganizationWorkPlanDto> organizationDtoGraphDto) {
        organizationDtoGraphDto.getUnwrappedNodeList()
                .stream()
                .map(OrganizationWorkPlanDto::getId)
                .forEach(organizationGraph::addVertex);

        organizationDtoGraphDto.closureDtos()
                .forEach(c -> organizationGraph.addEdge(c.getSource(), c.getTarget()));
    }

    @Override
    public int getTopologicalIndex(OrganizationWorkPlanDto owner1) {
        if (topologicalOrderMap == null) {
            initializeTopologicalOrderMap();
        }
        return topologicalOrderMap.get(owner1.getId());
    }

    @Override
    public int getNetworkSize(OrganizationWorkPlanDto organizationWorkPlanDto) {
        Long organizationWorkPlanDtoId = organizationWorkPlanDto.getId();
        if (!networkSizeMap.containsKey(organizationWorkPlanDtoId)) {
            computeNetworkSize(organizationWorkPlanDtoId);
        }
        return networkSizeMap.get(organizationWorkPlanDtoId);

    }

    private void computeNetworkSize(Long startingVertex) {
        List<Long> vertexList = new ArrayList<>();
        BreadthFirstIterator<Long, DefaultEdge> breadthFirstIterator = new BreadthFirstIterator<>(organizationGraph, startingVertex);
        breadthFirstIterator.forEachRemaining(vertexList::add);
        int networkSize = vertexList.size();
        vertexList.forEach(v -> networkSizeMap.put(v, networkSize));
    }

    private void initializeTopologicalOrderMap() {
        topologicalOrderMap = new HashMap<>();
        for (int i = 0; i < getTopologicalOrder().size(); i++) {
            topologicalOrderMap.put(topologicalOrder.get(i), i);
        }
    }

    private List<Long> getTopologicalOrder() {
        if (topologicalOrder == null) {
            TopologicalOrderIterator<Long, DefaultEdge> longDefaultEdgeTopologicalOrderIterator = new TopologicalOrderIterator<>(organizationGraph);
            topologicalOrder = new ArrayList<>();
            longDefaultEdgeTopologicalOrderIterator.forEachRemaining(topologicalOrder::add);
        }
        return topologicalOrder;
    }
}
