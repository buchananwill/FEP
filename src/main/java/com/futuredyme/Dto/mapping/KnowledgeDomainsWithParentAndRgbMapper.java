package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgb;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface KnowledgeDomainsWithParentAndRgbMapper {

    KnowledgeDomainsWithParentAndRgbDto toDto(KnowledgeDomainsWithParentAndRgb knowledgeDomainsWithParentAndRgb);


}