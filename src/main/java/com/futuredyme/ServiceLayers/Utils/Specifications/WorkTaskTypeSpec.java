package com.futuredyme.ServiceLayers.Utils.Specifications;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.springframework.data.jpa.domain.Specification;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecification;

public class WorkTaskTypeSpec {
    public static Specification<WorkTaskType> hasKnowledgeLevelOrdinal(Integer levelOrdinal) {
        return createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), levelOrdinal);
    }
    public static Specification<WorkTaskType> hasKnowledgeLevelSeriesId(Long id) {
        return createSpecification((root -> root.get("knowledgeLevel").get("knowledgeLevelSeries").get("id")), id);
    }

    public static Specification<WorkTaskType> hasKnowledgeDomainId(Long id) {
        return createSpecification(root -> root.get("knowledgeDomain").get("id"), id);
    }
    public static Specification<WorkTaskType> hasKnowledgeDomainName(String knowledgeDomainName) {
        return createSpecification(root -> root.get("knowledgeDomain").get("name"), knowledgeDomainName);
    }


    public static Specification<WorkTaskType> hasValidationTypeName(String name) {
        return createSpecification(root -> root.get("validationType").get("name"), name);
    }


    public static Specification<WorkTaskType> hasName(String name) {
        return createSpecification(root -> root.get("name").get("name"), name);
    }

    public static Specification<WorkTaskType> hasKnowledgeLevelName(String knowledgeLevelName) {
        return createSpecification(workTaskTypeRoot -> workTaskTypeRoot.get("knowledgeLevel").get("name"), knowledgeLevelName);
    }
}
