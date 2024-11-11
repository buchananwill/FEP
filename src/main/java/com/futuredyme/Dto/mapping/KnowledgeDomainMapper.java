package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(uses = {ColorMapper.class}, componentModel = MappingConstants.ComponentModel.SPRING)
public interface KnowledgeDomainMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "shortCode", target = "shortCode")
    KnowledgeDomainDto toDto(KnowledgeDomain knowledgeDomain);


}
