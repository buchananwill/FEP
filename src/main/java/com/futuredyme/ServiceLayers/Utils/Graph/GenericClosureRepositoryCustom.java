package com.futuredyme.ServiceLayers.Utils.Graph;

import java.util.List;

public interface GenericClosureRepositoryCustom<T> {

    List<T> findNodesWithParentChild(Class<T> entityType, Class<?> closureEntityType);
}
