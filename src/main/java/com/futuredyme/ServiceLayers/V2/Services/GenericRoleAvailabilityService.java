package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Tertiary.RoleAvailabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Predicate;

@Service
public abstract class GenericRoleAvailabilityService<
        Role extends LongIdentifiable & SelfSerializing<Role, ?, Long>,
        A extends RoleAvailability<Role>& SelfSerializing<A, Dto, Long> & IdSettable<Long>, 
        Dto extends DtoWrapper<A, Dto, Long> & IntersectionDto<Long, Long> & RoleAvailabilityDto>
        extends AbstractBiIntersectionService<A, Dto, Role,Long, CycleSubspan, Long> {

    protected abstract JpaRepository<A, Long> availabilityRepository();
    protected abstract JpaSpecificationExecutor<A> roleSpecificationExecutor();

    protected abstract JpaRepository<Role, Long> roleRepository();

    protected abstract CycleSubspanRepository cycleSubspanRepository();



    @Override
    protected PatchFromDto<A, Dto> getPatchingFunction() {
        return (providerRoleAvailability, providerRoleAvailabilityDto) -> {
            providerRoleAvailability.setAvailabilityCode(AvailabilityCode.values()[providerRoleAvailabilityDto.getAvailabilityCode()]);
            return providerRoleAvailability;
        };
    }

    @Override
    protected JpaRepository<A, Long> getRepository() {
        return availabilityRepository();
    }

    @Override
    protected JpaSpecificationExecutor<A> getSpecificationExecutor() {
        return roleSpecificationExecutor();
    }


    @Override
    protected CycleSubspanDto convertColumnEntityToDto(CycleSubspan cycleSubspan) {
        return cycleSubspan.convertToDto();
    }

    @Override
    protected Object convertRowEntityToDto(Role providerRole) {
        return providerRole.convertToDto();
    }

    @Override
    protected JpaRepository<Role, Long> getRowEntityUJpaRepository() {
        return roleRepository();
    }

    @Override
    protected JpaRepository<CycleSubspan, Long> getColumnEntityJpaRepository() {
        return cycleSubspanRepository();
    }

    @Override
    protected Predicate<Dto> getSaveTransientEntityPredicate() {
        return providerRoleAvailabilityDto -> !AvailabilityCode.values()[(providerRoleAvailabilityDto.getAvailabilityCode())].equals(AvailabilityCode.FALSE);
    }

    @Override
    protected String getEntityBFieldName() {
        return CycleSubspan.CAMEL_CASE;
    }

}
