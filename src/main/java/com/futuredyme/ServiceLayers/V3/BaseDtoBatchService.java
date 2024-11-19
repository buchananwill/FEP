package com.futuredyme.ServiceLayers.V3;


import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BaseDtoBatchService<Dto> {

    @Transactional
    List<Dto> createSaveAndFlushEntitiesFromDtoList(List<Dto> dtoList);

    @Transactional
    List<Dto> updateEntitiesFromDtoListAndSave(List<Dto> dtoList);

    @Transactional
    void deleteEntitiesFromIdList(List<Long> idList);


}
