package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import java.util.Set;

public interface ResourceFlowGraphInterface {

    void setTaskLoad(Long taskId, double load);

    void addResource(Long resourceId, double capacity);

    void addResource(Long resourceId);

    void addTask(Long taskId, double load);

    void addTask(Long taskId);

    void addTaskResourcePath(Long taskId, Long resourceId, double capacity);

    void addTaskResourcePath(Long taskId, Long resourceId);

    double computeMaxFlow();

    void addResources(Set<Long> resourceIdSet);

    void setMaxResourceCapacity(Long id, int size);

    void addResourceIfNotPresent(Long baseResourceId, int load);

    void resetEdgeAccessCache();

    void setCachedEdgesToWeightZero();
}
