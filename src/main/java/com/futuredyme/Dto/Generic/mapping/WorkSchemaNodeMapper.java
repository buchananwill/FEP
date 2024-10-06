package com.futuredyme.Dto.Generic.mapping;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper()
public interface WorkSchemaNodeMapper {

    WorkSchemaNodeMapper INSTANCE = Mappers.getMapper(WorkSchemaNodeMapper.class);

    @Mapping(source = "workProjectSeriesSchema.id", target = "workProjectSeriesSchemaId")
    @Mapping(source = "carousel.id", target = "carouselId")
    @Mapping(source = "carouselGroup.id", target = "carouselGroupId")
    @Mapping(source = "knowledgeLevel.id", target = "knowledgeLevelId")
    @Mapping(source = "knowledgeDomain.id", target = "knowledgeDomainId")
    @Mapping(source = "carouselOption.id", target = "carouselOptionId")
    @Mapping(source = "workSchemaNodeAssignmentIds", target = "workSchemaNodeAssignmentIds")
    WorkSchemaNodeDto toDto(WorkSchemaNode entity);

}
