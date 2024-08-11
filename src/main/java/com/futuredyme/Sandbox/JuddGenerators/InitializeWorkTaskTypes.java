package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.WorkTaskTypeName;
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
        ServiceCategory secondaryServiceCategory = Find.findUniquelyNamedEntityByName(session, SECONDARY, ServiceCategory.class);
        ValidationType attendance = Find.findUniquelyNamedEntityByName(session, ServiceConstants.ATTENDANCE, ValidationType.class);
        ProviderRoleType teacherRoleType = Find.findUniquelyNamedEntityByName(session, PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME, ProviderRoleType.class);
        AssetRoleType classroomRoleType = Find.findUniquelyNamedEntityByName(session, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, AssetRoleType.class);
        WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement = new WorkTaskTypeResourceRequirement();
        session.persist(workTaskTypeResourceRequirement);
        session.persist(new ResourceRequirementItem(workTaskTypeResourceRequirement, teacherRoleType, classroomRoleType));


        WorkTaskType teaching = new WorkTaskType(findOrCreateWorkTaskTypeName(session, TEACHING), knowledgeDomainMap.get(GENERAL), knowledgeLevelMap.get(SECONDARY), attendance);

        List<WorkTaskType> workTaskTypes = new ArrayList<>();
        workTaskTypes.add(teaching);

        Map<KnowledgeDomain, WorkTaskType> subjectBaseTypeMap = new HashMap<>();

        for (KnowledgeLevel knowledgeLevel : knowledgeLevelMap.values()) {
            if (!knowledgeLevel.getServiceCategory().equals(secondaryServiceCategory)) continue;
            for (KnowledgeDomain knowledgeDomain : knowledgeDomainMap.values()) {
                if (knowledgeDomain.getName().equals(AcademicConstants.GENERAL)) continue;
                WorkTaskType subjectLessonBaseType = subjectBaseTypeMap.computeIfAbsent(knowledgeDomain, k -> {
                    String name = String.format("%s", knowledgeDomain.getName());
                    WorkTaskTypeName taskTypeName = findOrCreateWorkTaskTypeName(session, name);
                    WorkTaskType workTaskType = new WorkTaskType(taskTypeName, k, null, attendance);
                    session.persist(workTaskType);
                    return workTaskType;
                });
                WorkTaskType workTaskType = new WorkTaskType(findOrCreateWorkTaskTypeName(session, String.format("%s: %s", subjectLessonBaseType.getName(), knowledgeLevel.getLevelOrdinal())), knowledgeDomain, knowledgeLevel, attendance);
                session.persist(workTaskType);
                workTaskTypes.add(workTaskType);
                if (knowledgeDomain.getName().equalsIgnoreCase(AcademicConstants.MATHS) && (knowledgeLevel.getName().contains(AcademicConstants.YEAR_12.toString()) || knowledgeLevel.getName().contains(AcademicConstants.YEAR_13.toString()))) {
                    WorkTaskType fMaths1 = new WorkTaskType(findOrCreateWorkTaskTypeName(session, String.format("%s: %s", AcademicConstants.FURTHER_MATHS_1, knowledgeLevel.getLevelOrdinal())), knowledgeDomain, knowledgeLevel, attendance);
                    session.persist(fMaths1);
                    WorkTaskType fMaths2 = new WorkTaskType(findOrCreateWorkTaskTypeName(session, String.format("%s: %s", AcademicConstants.FURTHER_MATHS_2, knowledgeLevel.getLevelOrdinal())), knowledgeDomain, knowledgeLevel, attendance);

                    session.persist(fMaths2);
                    workTaskTypes.add(fMaths1);
                    workTaskTypes.add(fMaths2);
                }
            }

        }
        for (WorkTaskType workTaskType : workTaskTypes) {
            workTaskType.setWorkTaskTypeResourceRequirement(workTaskTypeResourceRequirement);
        }


        Create.persistEntityList(session, workTaskTypes);
    }

    private static @NotNull WorkTaskTypeName findOrCreateWorkTaskTypeName(Session session, String name) {
        return Optional.ofNullable(Find.findUniquelyNamedEntityByName(session, name, WorkTaskTypeName.class)).orElseGet(() -> {
            WorkTaskTypeName workTaskTypeName = new WorkTaskTypeName(name);
            session.persist(workTaskTypeName);
            return workTaskTypeName;
        });
    }
}
