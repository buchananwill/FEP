package com.futuredyme.ServiceLayers.Specifications;

import org.springframework.data.jpa.domain.Specification;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecification;

public class WorkTaskTypeSpec {
    public static Specification<com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType> hasServiceCategoryId(Long id) {
        return createSpecification((root -> root.get("serviceCategory").get("id")), id);
    }

    public static Specification<com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType> hasKnowledgeDomainId(Long id) {
        return createSpecification(root -> root.get("knowledgeDomain").get("id"), id);
    }

    public static Specification<com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType> hasKnowledgeLevelOrdinal(Integer levelOrdinal) {
        return createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), levelOrdinal);
    }

    public static Specification<com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType> hasValidationTypeId(Long id) {
        return createSpecification(root -> root.get("validationType").get("id"), id);
    }
}
