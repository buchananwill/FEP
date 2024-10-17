package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserRoleTypeMapper {

    UserRoleTypeDto toDto(UserRoleType userRoleType);


}