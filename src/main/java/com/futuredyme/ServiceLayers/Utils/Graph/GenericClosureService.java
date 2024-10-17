package com.futuredyme.ServiceLayers.Utils.Graph;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenericClosureService<T, C> {


    private final GenericClosureRepositoryCustomImpl<T, C> genericClosureRepository;

    public GenericClosureService(GenericClosureRepositoryCustomImpl<T, C> genericClosureRepository) {
        this.genericClosureRepository = genericClosureRepository;
    }

    public List<T> findNodesWithOneParent(Class<T> entityType, Class<?> closureEntityType) {
        return genericClosureRepository.findNodesWithParentChild(entityType, closureEntityType);
    }

    public List<Long> findDescendantsOf(Class<T> entityType, Class<C> closureEntityType, Long id) {
        return genericClosureRepository.findDescendantsOf(entityType, closureEntityType, id);
    }
}
