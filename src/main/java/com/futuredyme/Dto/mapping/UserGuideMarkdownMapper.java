package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.ui.UserGuideMarkdown;
import com.futuredyme.Entities.ui.UserGuideMarkdownDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserGuideMarkdownMapper {
    UserGuideMarkdown toEntity(UserGuideMarkdownDto userGuideMarkdownDto);

    UserGuideMarkdownDto toDto(UserGuideMarkdown userGuideMarkdown);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    UserGuideMarkdown partialUpdate(UserGuideMarkdownDto userGuideMarkdownDto, @MappingTarget UserGuideMarkdown userGuideMarkdown);
}