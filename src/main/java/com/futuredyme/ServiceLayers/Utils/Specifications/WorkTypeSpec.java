package com.futuredyme.ServiceLayers.Utils.Specifications;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import org.springframework.data.jpa.domain.Specification;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecification;

public class WorkTypeSpec {
    public static Specification<WorkType> hasKnowledgeLevelOrdinal(Integer levelOrdinal) {
        return createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), levelOrdinal);
    }
    public static Specification<WorkType> hasKnowledgeLevelSeriesId(Long id) {
        return createSpecification((root -> root.get("knowledgeLevel").get("knowledgeLevelSeries").get("id")), id);
    }

    public static Specification<WorkType> hasKnowledgeDomainId(Long id) {
        return createSpecification(root -> root.get("knowledgeDomain").get("id"), id);
    }
    public static Specification<WorkType> hasKnowledgeDomainName(String knowledgeDomainName) {
        return createSpecification(root -> root.get("knowledgeDomain").get("name"), knowledgeDomainName);
    }


    public static Specification<WorkType> hasValidationTypeName(String name) {
        return createSpecification(root -> root.get("validationType").get("name"), name);
    }


    public static Specification<WorkType> hasCategoryName(String name) {
        return createSpecification(root -> root.get("workTypeCategory").get("name"), name);
    }

    public static Specification<WorkType> hasKnowledgeLevelName(String knowledgeLevelName) {
        return createSpecification(workTypeRoot -> workTypeRoot.get("knowledgeLevel").get("name"), knowledgeLevelName);
    }
}
