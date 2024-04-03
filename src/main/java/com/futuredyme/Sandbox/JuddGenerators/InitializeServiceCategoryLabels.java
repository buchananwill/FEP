package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Hibernate.Create;
import org.hibernate.Session;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;

@Component
@Profile("init-judd")
public class InitializeServiceCategoryLabels implements Consumer<Session> {

    @Override
    public void accept(Session session) {

        ServiceCategory.Builder categoryBuilder = new ServiceCategory.Builder();

        // UK Education in General
        ServiceCategory ukEducationServiceCategory = categoryBuilder
                .setKnowledgeLevelDescriptor(AcademicConstants.STAGE)
                .setKnowledgeDomainDescriptor(AcademicConstants.CURRICULUM)
                .setName(AcademicConstants.UK_EDUCATION_SYSTEM)
                .build();
        session.persist(ukEducationServiceCategory);

        List<KnowledgeDomain> knowledgeDomains = new ArrayList<>();
        for (String domain : List.of(ACADEMIC, PSHE)) {
            KnowledgeDomain knowledgeDomain = new KnowledgeDomain(domain, ukEducationServiceCategory);
            knowledgeDomains.add(knowledgeDomain);
        }

        List<KnowledgeLevel> knowledgeLevels = new ArrayList<>();
        int stageOrdinal = 1;
        for (String stage : List.of(EARLY_YEARS, PRIMARY, SECONDARY, FURTHER, HIGHER)) {
            KnowledgeLevel knowledgeLevel = new KnowledgeLevel(stage, ukEducationServiceCategory, stageOrdinal);
            stageOrdinal++;
            knowledgeLevels.add(knowledgeLevel);
        }
        Create.persistEntityList(session, knowledgeLevels);
        Create.persistEntityList(session, knowledgeDomains);

        InteractionBasedValidation attendance = new InteractionBasedValidation(ServiceConstants.ATTENDANCE);
        session.persist(attendance);



        // Secondary Education specifically
        ServiceCategory secondaryEducation = categoryBuilder
                .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                .setKnowledgeDomainDescriptor(ACADEMIC_SUBJECT)
                .setName(SECONDARY)
                .build();
        session.persist(secondaryEducation);

        // I.e. the using of emotional intelligence to care for the individual.
        ServiceCategory pastoralSupport = categoryBuilder
                .setKnowledgeLevelDescriptor(SUPPORT_LEVEL)
                .setKnowledgeDomainDescriptor(SUPPORT_TYPE)
                .setName(PASTORAL_SUPPORT)
                .build();
        session.persist(pastoralSupport);

        // Work Task Types
        KnowledgeDomain generalKnowledge = new KnowledgeDomain(GENERAL, secondaryEducation);
        session.persist(generalKnowledge);



        knowledgeLevels.clear();
        knowledgeDomains.clear();
        for (String subject : SUBJECTS) {
            knowledgeDomains.add(new KnowledgeDomain(subject, secondaryEducation));
        }

        int yearOrdinal = 7;
        for (String academicYear : ACADEMIC_YEARS) {
            KnowledgeLevel knowledgeLevel = new KnowledgeLevel(academicYear, secondaryEducation, yearOrdinal);
            knowledgeLevels.add(knowledgeLevel);
            yearOrdinal++;

        }



        Create.persistEntityList(session, knowledgeDomains);
        Create.persistEntityList(session, knowledgeLevels);




    }
}
