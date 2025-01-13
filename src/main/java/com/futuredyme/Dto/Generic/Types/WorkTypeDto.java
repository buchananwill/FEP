package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.WorkTypeCategoryDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import lombok.Getter;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link WorkType}
 */
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)

public class WorkTypeDto implements DtoWrapper<WorkType, WorkTypeDto, Long>,Serializable {

    private final WorkTypeCategoryDto workTypeCategory;

    private final Long id;

    private final KnowledgeDomainDto knowledgeDomain;

    @Nullable
    private final KnowledgeLevelDto knowledgeLevel;



    public WorkTypeDto(
            Long id, WorkTypeCategoryDto workTypeCategory,
            KnowledgeDomainDto knowledgeDomain,
            @Nullable KnowledgeLevelDto knowledgeLevel) {
        this.workTypeCategory = workTypeCategory;
        this.id = id;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;

    }

    public @Nullable Long getKnowledgeLevelSeriesId() {
        return Optional.ofNullable(knowledgeLevel).map(KnowledgeLevelDto::getKnowledgeLevelSeriesId).orElse(null);
    }

    @JsonIgnore
    public String getKnowledgeDomainName() {
        return getKnowledgeDomain() != null ? getKnowledgeDomain().getName() : null;
    }

    @JsonIgnore
    public Long getKnowledgeDomainId() {
        return getKnowledgeDomain() != null ? getKnowledgeDomain().getId() : null;
    }

    @JsonIgnore
    public String getKnowledgeLevelName() {
        return getKnowledgeLevel() != null ? getKnowledgeLevel().getName() : null;
    }

    @JsonIgnore
    public Integer getKnowledgeLevelLevelOrdinal() {
        return getKnowledgeLevel() != null ? getKnowledgeLevel().getLevelOrdinal() : null;
    }

    @JsonIgnore
    public Long getKnowledgeLevelId() {
        return getKnowledgeLevel() != null ? getKnowledgeLevel().getId() : null;
    }

    @JsonIgnore
    public String getCategoryName() {
        return workTypeCategory == null ? null : workTypeCategory.name();
    }
}