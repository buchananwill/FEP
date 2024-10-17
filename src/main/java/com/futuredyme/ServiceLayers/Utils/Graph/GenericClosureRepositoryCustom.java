package com.futuredyme.ServiceLayers.Utils.Graph;

import java.util.List;

public interface GenericClosureRepositoryCustom<N, C> {

    List<N> findNodesWithParentChild(Class<N> entityType, Class<?> closureEntityType);

    List<Long> findDescendantsOf(Class<N> entityType, Class<C> closureEntityType, Long id);
}
