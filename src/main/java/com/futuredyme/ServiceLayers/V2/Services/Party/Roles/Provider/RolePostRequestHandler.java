package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.AvailabilityPostRequest;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Dto.SuitabilityPostRequest;
import com.futuredyme.Entities.Interfaces.RatingEntity;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;


public abstract class RolePostRequestHandler<BaseEntityDto, BaseEntity, RoleEntity> {

    protected abstract CycleSubspanService cycleSubspanService();



    protected abstract Function<BaseEntityDto, BaseEntity> baseEntityDtoPersister();
    protected abstract BiFunction<
            BaseEntity, String,
            Function<WorkTaskType, RatingEntity>
            > suitabilityPipelineFunction();
protected abstract WorkTaskTypeService workTaskTypeService();
    protected abstract BiFunction<BaseEntity, String, RoleEntity> roleEntityBiFunction();
    protected abstract BiFunction<RoleEntity, CycleSubspan, RoleAvailability<RoleEntity>> availabilityBiFunction();

    private List<CycleSubspan> getCycleSubspans(AvailabilityPostRequest availabilityPostRequest) {
        return cycleSubspanService().getCycleSubspansWithinRange(availabilityPostRequest.day(), availabilityPostRequest.startTime(), availabilityPostRequest.endTime());
    }

    @Transactional
    public void handlePostRequest(RolePostRequest<BaseEntityDto> request) {
        BaseEntity baseEntity = baseEntityDtoPersister().apply(request.getBaseEntity());
        createSuitabilities(request.getSuitabilities(), baseEntity);
        createAvailabilities(request.getAvailabilities(), baseEntity);
    }

    private void createAvailabilities(List<AvailabilityPostRequest> availabilities, BaseEntity baseEntity) {
        for (AvailabilityPostRequest availability : availabilities) {
            List<CycleSubspan> cycleSubspans = getCycleSubspans(availability);
            availability.roleTypeNames().stream()
                    .map(typeName -> roleEntityBiFunction().apply(baseEntity, typeName))
                    .flatMap(role -> cycleSubspans.stream().map(cs -> availabilityBiFunction().apply(role, cs)))
                    .forEach(roleAvailability -> roleAvailability.setAvailabilityCode(availability.availabilityCode()));



        }
    }

    private void createSuitabilities(List<SuitabilityPostRequest> suitabilities, BaseEntity baseEntity) {
        for (SuitabilityPostRequest suitability : suitabilities) {
            List<WorkTaskType> workTaskTypes = workTaskTypeService().getWorkTaskTypes(suitability.workTaskTypeMatrix());
            List<Function<WorkTaskType, RatingEntity>> secondFunctionList = suitability.roleTypes().stream()
                    .map(string -> suitabilityPipelineFunction().apply(baseEntity, string))
                    .toList();
            workTaskTypes.stream()
                    .flatMap(wtt -> secondFunctionList.stream().map(fun -> fun.apply(wtt)))
                    .forEach(rating -> rating.setRating(suitability.rating()));
        }
    }


}
