package com.futuredyme.ServiceLayers.Dto.Generic;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class IdReferencedIntersectionTableDto<U, W> implements Serializable {
    private final Map<U, List<W>> table;

    public IdReferencedIntersectionTableDto(Map<U, List<W>> table) {
        this.table = table;
    }

    public Map<U, List<W>> getTable() {
        return table;
    }
}
