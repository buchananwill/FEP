package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Hibernate.Create;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;

@Component
@Profile("init-judd")
public class InitializeWorkTaskTypes implements Consumer<Session> {
    @Override
    public void accept(Session session) {
        Map<String, KnowledgeDomain> knowledgeDomainMap = Find.findAllKnowledgeDomains(session).stream().collect(Collectors.toMap(
                KnowledgeDomain::getName,
                Function.identity()
        ));
        Map<String, KnowledgeLevel> knowledgeLevelMap = Find.findAllKnowledgeLevels(session).stream().collect(Collectors.toMap(
                KnowledgeLevel::getName,
                Function.identity()
        ));
        KnowledgeLevelSeries secondaryKnowledgeLevelSeries = Find.findUniquelyNamedEntityByName(session, SECONDARY, KnowledgeLevelSeries.class);
        ValidationType attendance = Find.findUniquelyNamedEntityByName(session, ServiceConstants.ATTENDANCE, ValidationType.class);
        ProviderRoleType teacherRoleType = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME, ProviderRoleType.class);
        AssetRoleType classroomRoleType = Find.findUniquelyNamedEntityByName(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, AssetRoleType.class);
        WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement = new WorkTaskTypeResourceRequirement();
        session.persist(workTaskTypeResourceRequirement);
        session.persist(new ResourceRequirementItem(workTaskTypeResourceRequirement, teacherRoleType, classroomRoleType));


        WorkTaskTypeName teaching = findOrCreateWorkTaskTypeName(session);

        List<WorkTaskType> workTaskTypes = new ArrayList<>();

        for (KnowledgeLevel knowledgeLevel : knowledgeLevelMap.values()) {
            if (!knowledgeLevel.getKnowledgeLevelSeries().equals(secondaryKnowledgeLevelSeries)) continue;
            for (KnowledgeDomain knowledgeDomain : knowledgeDomainMap.values()) {
                if (knowledgeDomain.getName().equals(AcademicConstants.GENERAL)) continue;

                WorkTaskType workTaskType = new WorkTaskType(teaching, knowledgeDomain, knowledgeLevel, attendance);
                session.persist(workTaskType);
                workTaskTypes.add(workTaskType);
            }

        }
        for (WorkTaskType workTaskType : workTaskTypes) {
            workTaskType.setWorkTaskTypeResourceRequirement(workTaskTypeResourceRequirement);
        }


        Create.persistEntityList(session, workTaskTypes);
    }

    private static @NotNull WorkTaskTypeName findOrCreateWorkTaskTypeName(Session session) {
        return Optional.ofNullable(Find.findUniquelyNamedEntityByName(session, AcademicConstants.TEACHING, WorkTaskTypeName.class)).orElseGet(() -> {
            WorkTaskTypeName workTaskTypeName = new WorkTaskTypeName(AcademicConstants.TEACHING);
            session.persist(workTaskTypeName);
            return workTaskTypeName;
        });
    }
}
