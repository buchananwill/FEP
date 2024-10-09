package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.SECONDARY;
import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.TEACHING;

@Component
@Profile("init-judd")
public class InitializeWorkTaskTypes implements Runnable {


    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository;
    private final ValidationTypeRepository validationTypeRepository;
    private final ProviderRoleTypeRepository providerRoleTypeRepository;
    private final AssetRoleTypeRepository assetRoleTypeRepository;
    private final WorkTaskTypeService workTaskTypeService;
    private final WorkTaskTypeRepository workTaskTypeRepository;

    public InitializeWorkTaskTypes(KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelRepository knowledgeLevelRepository, KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository, ValidationTypeRepository validationTypeRepository, ProviderRoleTypeRepository providerRoleTypeRepository, AssetRoleTypeRepository assetRoleTypeRepository, WorkTaskTypeService workTaskTypeService, WorkTaskTypeRepository workTaskTypeRepository) {
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.knowledgeLevelSeriesRepository = knowledgeLevelSeriesRepository;
        this.validationTypeRepository = validationTypeRepository;
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        this.assetRoleTypeRepository = assetRoleTypeRepository;
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @Transactional
    @Override
    public void run() {
        Map<String, KnowledgeDomain> knowledgeDomainMap = knowledgeDomainRepository.findAll().
                stream().collect(Collectors.toMap(
                KnowledgeDomain::getName,
                Function.identity()
        ));
        Map<String, KnowledgeLevel> knowledgeLevelMap =  knowledgeLevelRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                KnowledgeLevel::getName,
                Function.identity()
        ));
        KnowledgeLevelSeries secondaryKnowledgeLevelSeries = knowledgeLevelSeriesRepository.findByName(SECONDARY);
        ValidationType attendance = validationTypeRepository.findByName(ServiceConstants.ATTENDANCE);
        ProviderRoleType teacherRoleType = providerRoleTypeRepository.findByName(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME).orElseThrow();
        ProviderRoleType assistantRoleType = providerRoleTypeRepository.findByName(PartyAndRoleTypes.ASSISTANT).orElseThrow();
        ProviderRoleType technicianRoleType = providerRoleTypeRepository.findByName(PartyAndRoleTypes.TECHNICIAN).orElseThrow();
        AssetRoleType classroomRoleType = assetRoleTypeRepository.findByName(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME).orElseThrow();



        WorkTaskTypeName teaching = workTaskTypeService.findOrCreateName(TEACHING);

        List<WorkTaskType> workTaskTypes = new ArrayList<>();

        for (KnowledgeLevel knowledgeLevel : knowledgeLevelMap.values()) {
            if (!knowledgeLevel.getKnowledgeLevelSeries().equals(secondaryKnowledgeLevelSeries)) continue;
            for (KnowledgeDomain knowledgeDomain : knowledgeDomainMap.values()) {
                if (knowledgeDomain.getName().equals(AcademicConstants.GENERAL)) continue;

                WorkTaskType workTaskType = new WorkTaskType(teaching, knowledgeDomain, knowledgeLevel, attendance);
                workTaskTypes.add(workTaskType);
            }

        }
        workTaskTypeRepository.saveAll(workTaskTypes);
        for (WorkTaskType workTaskType : workTaskTypes) {
            workTaskType.addResourceRequirementItem(teacherRoleType, classroomRoleType);
        }

//        randomlyAddASecondRequirementToSomeWorkTaskTypes(workTaskTypes, List.of(teacherRoleType, assistantRoleType, technicianRoleType), classroomRoleType);

    }

    private void randomlyAddASecondRequirementToSomeWorkTaskTypes(List<WorkTaskType> workTaskTypes, List<ProviderRoleType> providerRoleTypes, AssetRoleType classroomRoleType) {
        ArrayList<WorkTaskType> copiedList = new ArrayList<>(workTaskTypes);
        Collections.shuffle(copiedList);
        int stopAt = Math.round((float) Math.random() * copiedList.size());
        for (int i = 0; i < stopAt; i++) {
            int prtIndex = (int) Math.round(Math.random() * (providerRoleTypes.size()));
            ProviderRoleType providerRoleType = prtIndex < providerRoleTypes.size() ? providerRoleTypes.get(prtIndex) : null;
            AssetRoleType assetRoleType = Math.random() > 0.5F ? classroomRoleType : null;
            copiedList.get(i).addResourceRequirementItem(providerRoleType, assetRoleType);
        }
    }


}
