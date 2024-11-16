package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationTypeRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameRepository;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelSeriesRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;

@Component
public class InitializeKnowledgeLevels implements Runnable {

    private final KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final WorkValidationTypeRepository workValidationTypeRepository;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;

    public InitializeKnowledgeLevels(KnowledgeLevelSeriesRepository knowledgeLevelSeriesRepository, KnowledgeLevelRepository knowledgeLevelRepository,
                                     WorkValidationTypeRepository workValidationTypeRepository, WorkTaskTypeNameRepository workTaskTypeNameRepository) {
        this.knowledgeLevelSeriesRepository = knowledgeLevelSeriesRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.workValidationTypeRepository = workValidationTypeRepository;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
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

        List<KnowledgeLevel> knowledgeLevels = new ArrayList<>();
        int stageOrdinal = -1;
        for (String stage : List.of(NURSERY, RECEPTION, YEAR_1, YEAR_2, YEAR_3, YEAR_4, YEAR_5, YEAR_6)) {
            KnowledgeLevel knowledgeLevel = new KnowledgeLevel(stage, stageOrdinal, primary);
            stageOrdinal++;
            knowledgeLevels.add(knowledgeLevel);
        }
        knowledgeLevelRepository.saveAll(knowledgeLevels);

        WorkValidationType attendance = new WorkValidationType(ServiceConstants.ATTENDANCE);

        workValidationTypeRepository.save(attendance);

//        workTaskTypeNameRepository.saveAndFlush(new WorkTaskTypeName(TEACHING));



        // Secondary Education specifically
        KnowledgeLevelSeries secondaryEducation = levelSeriesBuilder
                .setKnowledgeLevelDescriptor(ACADEMIC_YEAR)
                .setName(SECONDARY)
                .build();
        knowledgeLevelSeriesRepository.save(secondaryEducation);



        knowledgeLevels.clear();


        int yearOrdinal = 7;
        for (String academicYear : ACADEMIC_YEARS) {
            KnowledgeLevel knowledgeLevel = new KnowledgeLevel(academicYear, yearOrdinal, secondaryEducation);
            knowledgeLevels.add(knowledgeLevel);
            yearOrdinal++;

        }

        knowledgeLevelRepository.saveAll(knowledgeLevels);




    }
}
