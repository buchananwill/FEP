package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Tertiary.AvailabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public abstract class GenericRoleAvailabilityService<
        Role extends LongIdentifiable & SelfSerializing<Role, ?, Long>,
        A extends RoleAvailability<Role>& SelfSerializing<A, Dto, Long> & IdSettable<Long>, 
        Dto extends DtoWrapper<A, Dto, Long> & IntersectionDto<Long, Long> & AvailabilityDto>
        extends AbstractBiIntersectionService<A, Dto, Role,Long, CycleSubspan, Long> {

    protected abstract JpaRepository<A, Long> providerRoleAvailabilityRepository();
    protected abstract JpaSpecificationExecutor<A> providerRoleSpecificationExecutor();

    protected abstract JpaRepository<Role, Long> providerRoleRepository();

    protected abstract CycleSubspanRepository cycleSubspanRepository();



    @Override
    protected PatchFromDto<A, Dto> getPatchingFunction() {
        return (providerRoleAvailability, providerRoleAvailabilityDto) -> {
            providerRoleAvailability.setAvailabilityCode(AvailabilityCode.values()[providerRoleAvailabilityDto.availabilityCode()]);
            return providerRoleAvailability;
        };
    }

    @Override
    protected JpaRepository<A, Long> getRepository() {
        return providerRoleAvailabilityRepository();
    }

    @Override
    protected JpaSpecificationExecutor<A> getSpecificationExecutor() {
        return providerRoleSpecificationExecutor();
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
        return providerRoleRepository();
    }

    @Override
    protected JpaRepository<CycleSubspan, Long> getColumnEntityJpaRepository() {
        return cycleSubspanRepository();
    }

    @Override
    protected Predicate<Dto> getSaveTransientEntityPredicate() {
        return providerRoleAvailabilityDto -> !AvailabilityCode.values()[(providerRoleAvailabilityDto.availabilityCode())].equals(AvailabilityCode.FALSE);
    }

    @Override
    protected String getEntityBFieldName() {
        return CycleSubspan.CAMEL_CASE;
    }

}
