package com.futuredyme.Dto.Generic.Graph;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Entities.Interfaces.Identifiable;

import java.util.List;

public record GraphDto<T extends Identifiable<?>>(
        List<DataNodeDto<T>> nodes,
        List<ClosureDto> closureDtos
) {

    @JsonIgnore
    public List<T> getUnwrappedNodeList() {
        return nodes.stream().map(DataNodeDto::data).toList();
    }

}
