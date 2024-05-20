package com.futuredyme.Dto.Generic.Graph;

import com.futuredyme.Entities.Interfaces.Identifiable;

import java.util.List;

public class GraphDtoPutRequestBody<T extends Identifiable<?>> {
    private final GraphDto<T> graphDto;

    private final List<Long> deletedNodeIdList;
    private final List<Long> deletedClosureIdList;

    public GraphDto<T> getGraphDto() {
        return graphDto;
    }

    public List<Long> getDeletedNodeIdList() {
        return deletedNodeIdList;
    }

    public List<Long> getDeletedClosureIdList() {
        return deletedClosureIdList;
    }

    public GraphDtoPutRequestBody(GraphDto<T> graphDto, List<Long> deletedNodeIdList, List<Long> deletedClosureIdList) {
        this.graphDto = graphDto;
        this.deletedNodeIdList = deletedNodeIdList;
        this.deletedClosureIdList = deletedClosureIdList;
    }
}
