package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.EntityViews.Party.UserRoleView;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserRoleViewMapper {

    @Mapping(source = "userRoleTypeName", target = "userRoleType.name")
    @Mapping(source = "userRoleTypeId", target = "userRoleType.id")
    UserRoleDto toDto(UserRoleView userRoleView);


}