package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.AvailabilityPostRequest;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Dto.SuitabilityPostRequest;
import com.futuredyme.Entities.Interfaces.RatingEntity;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;


public abstract class RolePostRequestHandler<BaseEntityDto, BaseEntity, RoleEntity, Suitability extends RatingEntity, Availability extends RoleAvailability<RoleEntity>, RoleDto> {

    protected abstract RoleDto toDto(RoleEntity entity);

    @Transactional
    public List<RoleDto> handlePostRequest(RolePostRequest<BaseEntityDto> request) {
        BaseEntity baseEntity = baseEntityDtoPersister().apply(request.getBaseEntity());
        createSuitabilities(request.getSuitabilities(), baseEntity);
        return createAvailabilities(request.getAvailabilities(), baseEntity).stream().map(this::toDto).toList();
    }

    protected abstract Function<BaseEntityDto, BaseEntity> baseEntityDtoPersister();

    private void createSuitabilities(List<SuitabilityPostRequest> suitabilities, BaseEntity baseEntity) {
        List<Suitability> suitabilityList = new ArrayList<>();
        for (SuitabilityPostRequest suitability : suitabilities) {
            List<WorkTaskType> workTaskTypes = workTaskTypeService().getOrCreateWorkTaskTypes(suitability.workTaskTypeMatrix().getSetMatrix());
            suitability.roleTypeNames().stream()
                    .flatMap(string ->
                        workTaskTypes.stream().map(wtt -> suitabilityPipelineWithoutSave(baseEntity, string, wtt))
                    )
                    .forEach(rating -> {
                        rating.setRating(suitability.rating());
                        suitabilityList.add(rating);
                    });
        }
        getSuitabilityRepository().saveAllAndFlush(suitabilityList);
    }

    private List<RoleEntity> createAvailabilities(List<AvailabilityPostRequest> availabilities, BaseEntity baseEntity) {
        List<Availability> availabilityList = new ArrayList<>();
        Set<RoleEntity> roleEntities = new HashSet<>();
        for (AvailabilityPostRequest availability : availabilities) {
            List<CycleSubspan> cycleSubspans = getCycleSubspans(availability);
            availability.roleTypeNames().stream()
                    .map(typeName -> roleEntityFromBaseAndTypeName().apply(baseEntity, typeName))
                    .flatMap(role -> {
                        roleEntities.add(role);
                        return cycleSubspans.stream().map(cs -> createWithoutSave(role, cs, availability.availabilityCode()));
                    })
                    .forEach(availabilityList::add);
        }
        postAvailabilityCreation(availabilityList);
        getAvailabilityRepository().saveAllAndFlush(availabilityList);
        return new ArrayList<>(roleEntities);
    }

protected abstract WorkTaskTypeService workTaskTypeService();

    protected abstract Suitability suitabilityPipelineWithoutSave(BaseEntity baseEntity, String roleTypeName, WorkTaskType workTaskType);

    protected abstract JpaRepository<Suitability, ?> getSuitabilityRepository();

    private List<CycleSubspan> getCycleSubspans(AvailabilityPostRequest availabilityPostRequest) {
        return cycleSubspanService().getCycleSubspansWithinRange(availabilityPostRequest.day(), availabilityPostRequest.startTime(), availabilityPostRequest.endTime());
    }

    protected abstract BiFunction<BaseEntity, String, RoleEntity> roleEntityFromBaseAndTypeName();

    protected abstract Availability createWithoutSave(RoleEntity roleEntity, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode);

    protected abstract JpaRepository<Availability, ?> getAvailabilityRepository();

    protected abstract CycleSubspanService cycleSubspanService();

    protected void postAvailabilityCreation(List<Availability> availabilities) {

    }


}
