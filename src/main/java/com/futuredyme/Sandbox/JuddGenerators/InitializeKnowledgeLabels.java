package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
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

//@Component
//@Profile("init-judd")
public class InitializeKnowledgeLabels implements Consumer<Session> {

    @Override
    public void accept(Session session) {

        KnowledgeLevelSeries.Builder levelSeriesBuilder = new KnowledgeLevelSeries.Builder();

        // UK Education in General
        KnowledgeLevelSeries primary = levelSeriesBuilder
                .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                .setName(PRIMARY)
                .build();
        session.persist(primary);

        List<KnowledgeDomain> knowledgeDomains = new ArrayList<>();
        for (String domain : List.of(ACADEMIC, PSHE)) {
            KnowledgeDomain knowledgeDomain = new KnowledgeDomain(domain);
            knowledgeDomains.add(knowledgeDomain);
        }

        List<KnowledgeLevel> knowledgeLevels = new ArrayList<>();
        int stageOrdinal = -1;
        for (String stage : List.of(NURSERY, RECEPTION, YEAR_1, YEAR_2, YEAR_3, YEAR_4, YEAR_5, YEAR_6)) {
            KnowledgeLevel knowledgeLevel = new KnowledgeLevel(stage, stageOrdinal, primary);
            stageOrdinal++;
            knowledgeLevels.add(knowledgeLevel);
        }
        Create.persistEntityList(session, knowledgeLevels);
        Create.persistEntityList(session, knowledgeDomains);

        InteractionBasedValidation attendance = new InteractionBasedValidation(ServiceConstants.ATTENDANCE);
        session.persist(attendance);



        // Secondary Education specifically
        KnowledgeLevelSeries secondaryEducation = levelSeriesBuilder
                .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                .setName(SECONDARY)
                .build();
        session.persist(secondaryEducation);


        // Work Task Types
        KnowledgeDomain generalKnowledge = new KnowledgeDomain(GENERAL);
        session.persist(generalKnowledge);



        knowledgeLevels.clear();
        knowledgeDomains.clear();
        for (String subject : SUBJECTS) {
            knowledgeDomains.add(new KnowledgeDomain(subject));
        }

        int yearOrdinal = 7;
        for (String academicYear : ACADEMIC_YEARS) {
            KnowledgeLevel knowledgeLevel = new KnowledgeLevel(academicYear, yearOrdinal, secondaryEducation);
            knowledgeLevels.add(knowledgeLevel);
            yearOrdinal++;

        }



        Create.persistEntityList(session, knowledgeDomains);
        Create.persistEntityList(session, knowledgeLevels);




    }
}
