package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class UserRoleTypeService extends AbstractTypeService<UserRole, UserRoleType, UserRoleTypeDto> {

    private final UserRoleTypeRepository userRoleTypeRepository;

    public UserRoleTypeService(UserRoleTypeRepository userRoleTypeRepository) {
        this.userRoleTypeRepository = userRoleTypeRepository;
    }

    @Override
    protected Specification<UserRoleType> createSpecFromDto(UserRoleTypeDto userRoleTypeDto) {
        String name = userRoleTypeDto.getName();
        return SpecificationUtils.createSpecification(root -> root.get("name"), name);
    }

    @Override
    protected Function<UserRoleTypeDto, UserRoleType> getEntityCreationFunction() {
        return (userRoleTypeDto -> new UserRoleType(userRoleTypeDto.getName()));
    }

    @Override
    protected JpaRepository<UserRoleType, Long> getRepository() {
        return userRoleTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<UserRoleType> getSpecificationExecutor() {
        return userRoleTypeRepository;
    }
}
