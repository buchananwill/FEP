package com.futuredyme.ServiceLayers.V3;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BaseDtoService<Dto> {

    List<Long> getEntityIdList();

    Dto getDtoById(Long id);

    List<Dto> getDtosFromIdList(List<Long> idList);

    @Transactional
    Dto createEntity(Dto entityDto);

    @Transactional
    Dto putEntity(Long id, Dto dto);

    @Transactional
    void deleteEntity(Long id);

    Page<Dto> getDtoPage(Pageable pageable);
    List<Dto> getDtoList();

    List<Dto> getDtosFromExampleList(List<Dto> exampleList);

}
