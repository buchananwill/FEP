package com.futuredyme.ServiceLayers.Utils.Graph;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenericClosureService<N, C> {


    private final GenericClosureRepositoryCustomImpl<N, C> genericClosureRepository;

    public GenericClosureService(GenericClosureRepositoryCustomImpl<N, C> genericClosureRepository) {
        this.genericClosureRepository = genericClosureRepository;
    }

    public List<N> findNodesWithOneParent(Class<N> entityType, Class<?> closureEntityType) {
        return genericClosureRepository.findNodesWithParentChild(entityType, closureEntityType);
    }

    public List<Long> findDescendantsOf(Class<N> entityType, Class<C> closureEntityType, Long id) {
        return genericClosureRepository.findDescendantsOf(entityType, closureEntityType, id);
    }
}
