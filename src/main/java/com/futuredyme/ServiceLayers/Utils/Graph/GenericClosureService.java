package com.futuredyme.ServiceLayers.Utils.Graph;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenericClosureService<T> {


    private final GenericClosureRepositoryCustomImpl<T> genericClosureRepository;

    public GenericClosureService(GenericClosureRepositoryCustomImpl<T> genericClosureRepository) {
        this.genericClosureRepository = genericClosureRepository;
    }

    public List<T> findNodesWithOneParent(Class<T> entityType, Class<?> closureEntityType) {
        return genericClosureRepository.findNodesWithParentChild(entityType, closureEntityType);
    }
}
