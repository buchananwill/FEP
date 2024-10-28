package com.futuredyme.Dto.mapping;

import com.futuredyme.Entities.Auth.AuthUserDto;
import com.futuredyme.Entities.Auth.User;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuthUserMapper {

    AuthUserDto toDto(User user);


}