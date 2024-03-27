package com.futuredyme.ServiceLayers.Dto.Utils;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Dto.Generic.IdReferencedIntersectionTableDto;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IntersectionTableDtoBuilder<T extends Identifiable<U>, U, V extends SelfSerializing<V, W>, W extends DtoWrapper<V, W>> {

    public IdReferencedIntersectionTableDto<U, W> buildTable(Map<T, List<V>> map) {
        Map<U, List<W>> dtoMap = new HashMap<>();
        for (Map.Entry<T, List<V>> tvEntry : map.entrySet()) {
            dtoMap.put(tvEntry.getKey().getId(), tvEntry.getValue().stream().map(V::convertToDto).toList());
        }
        return new IdReferencedIntersectionTableDto<>(dtoMap);
    }
}
