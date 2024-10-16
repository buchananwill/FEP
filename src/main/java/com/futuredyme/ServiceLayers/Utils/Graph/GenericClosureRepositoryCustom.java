package com.futuredyme.ServiceLayers.Utils.Graph;

import java.util.List;

public interface GenericClosureRepositoryCustom<T> {

    List<T> findNodesWithParentChild(Class<T> entityType, Class<?> closureEntityType);

    List<T> findDescendantsOf(Class<T> entityType, Class<?> closureEntityType, Long id);
}
