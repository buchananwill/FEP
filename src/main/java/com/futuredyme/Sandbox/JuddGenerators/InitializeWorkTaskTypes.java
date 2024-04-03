package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Hibernate.Create;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import org.hibernate.Session;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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


        WorkTaskType secondaryTeaching = new WorkTaskType(TEACHING, knowledgeDomainMap.get(GENERAL), knowledgeLevelMap.get(SECONDARY), attendance);

        List<WorkTaskType> workTaskTypes = new ArrayList<>();
        workTaskTypes.add(secondaryTeaching);


        WorkTaskType carouselMasterType = new WorkTaskType(CAROUSEL_WORK_TASK_TYPE, knowledgeDomainMap.get(GENERAL), knowledgeLevelMap.get(SECONDARY), attendance);

        session.persist(carouselMasterType);
        carouselMasterType.attachToParent(secondaryTeaching);

        Map<KnowledgeDomain, WorkTaskType> subjectBaseTypeMap = new HashMap<>();


        for (KnowledgeLevel knowledgeLevel : knowledgeLevelMap.values()) {
            if (!knowledgeLevel.getServiceCategory().equals(secondaryServiceCategory)) continue;
            for (KnowledgeDomain knowledgeDomain : knowledgeDomainMap.values()) {
                if (knowledgeDomain.getName().equals(AcademicConstants.GENERAL)) continue;
                WorkTaskType subjectLessonBaseType = subjectBaseTypeMap.computeIfAbsent(knowledgeDomain, k -> {
                    WorkTaskType workTaskType = new WorkTaskType(String.format("%s: %s", TEACHING, knowledgeDomain.getName()), k, knowledgeLevel, attendance);
                    session.persist(workTaskType);
                    workTaskType.attachToParent(secondaryTeaching);
                    return workTaskType;
                });
                WorkTaskType workTaskType = new WorkTaskType(String.format("%s: %s", subjectLessonBaseType.getName(), knowledgeLevel.getName()), knowledgeDomain, knowledgeLevel, attendance);
                session.persist(workTaskType);
                workTaskType.attachToParent(subjectLessonBaseType);
                workTaskTypes.add(workTaskType);
                if (knowledgeDomain.getName().equalsIgnoreCase(AcademicConstants.MATHS) && (knowledgeLevel.getName().contains(AcademicConstants.YEAR_12.toString()) || knowledgeLevel.getName().contains(AcademicConstants.YEAR_13.toString()))) {
                    WorkTaskType fMaths1 = new WorkTaskType(String.format("%s: %s: %s", TEACHING, AcademicConstants.FURTHER_MATHS_1, knowledgeLevel.getName()), knowledgeDomain, knowledgeLevel, attendance);
                    session.persist(fMaths1);
                    fMaths1.attachToParent(workTaskType);
                    WorkTaskType fMaths2 = new WorkTaskType(String.format("%s: %s: %s", TEACHING, AcademicConstants.FURTHER_MATHS_2, knowledgeLevel.getName()), knowledgeDomain, knowledgeLevel, attendance);

                    session.persist(fMaths2);
                    fMaths2.attachToParent(workTaskType);
                    workTaskTypes.add(fMaths1);
                    workTaskTypes.add(fMaths2);
                }
            }

            WorkTaskType carouselWorkTaskType = new WorkTaskType(String.format("%s via %s: %s", TEACHING, AcademicConstants.CAROUSEL_WORK_TASK_TYPE, knowledgeLevel.getName())
                    , knowledgeDomainMap.get(GENERAL), knowledgeLevel, attendance
            );


            session.persist(carouselWorkTaskType);

            carouselWorkTaskType.attachToParent(carouselMasterType);
        }


        Create.persistEntityList(session, workTaskTypes);
    }
}
