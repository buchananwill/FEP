package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeLeaf;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeLeafDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkSchemaNodeLeafMapper {

    WorkSchemaNodeLeafDto toDto(WorkSchemaNodeLeaf workSchemaNodeLeaf);


}