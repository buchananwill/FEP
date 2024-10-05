package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Hibernate.Create;
import com.futuredyme.ServiceLayers.Repositories.InteractionBasedValidationRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelSeriesRepository;
import org.hibernate.Session;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;

@Component
@Profile("init-judd")
public class InitializeKnowledgeLabels implements Runnable {

    private final KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final InteractionBasedValidationRepository interactionBasedValidationRepository;

    public InitializeKnowledgeLabels(KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository, KnowledgeLevelRepository knowledgeLevelRepository, KnowledgeDomainRepository knowledgeDomainRepository, InteractionBasedValidationRepository interactionBasedValidationRepository) {
        this.knowledgeLevelSeriesRepository = knowledgeLevelSeriesRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.interactionBasedValidationRepository = interactionBasedValidationRepository;
    }

    @Transactional
    public void run() {

        KnowledgeLevelSeries.Builder levelSeriesBuilder = new KnowledgeLevelSeries.Builder();



        // UK Education in General
        KnowledgeLevelSeries primary = levelSeriesBuilder
                .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                .setName(PRIMARY)
                .build();

        knowledgeLevelSeriesRepository.save(primary);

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
        knowledgeLevelRepository.saveAll(knowledgeLevels);
        knowledgeDomainRepository.saveAll(knowledgeDomains);

        InteractionBasedValidation attendance = new InteractionBasedValidation(ServiceConstants.ATTENDANCE);

        interactionBasedValidationRepository.save(attendance);



        // Secondary Education specifically
        KnowledgeLevelSeries secondaryEducation = levelSeriesBuilder
                .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                .setName(SECONDARY)
                .build();
        knowledgeLevelSeriesRepository.save(secondaryEducation);

        // Work Task Types
        KnowledgeDomain generalKnowledge = new KnowledgeDomain(GENERAL);
        knowledgeDomainRepository.save(generalKnowledge);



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


        knowledgeDomainRepository.saveAll(knowledgeDomains);
        knowledgeLevelRepository.saveAll(knowledgeLevels);




    }
}
