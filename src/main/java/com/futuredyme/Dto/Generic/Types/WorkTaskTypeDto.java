package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link WorkTaskType}
 */
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)

public class WorkTaskTypeDto implements Serializable, TypeDto<WorkTaskType, WorkTaskTypeDto> {

    @NotBlank
    @NotEmpty
    private final String name;

    private final Long id;

    private final KnowledgeDomainDto knowledgeDomain;

    @Nullable
    private final KnowledgeLevelDto knowledgeLevel;



    public WorkTaskTypeDto(
            Long id, String name,
            KnowledgeDomainDto knowledgeDomain,
            @Nullable KnowledgeLevelDto knowledgeLevel) {
        this.name = name;
        this.id = id;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;

    }

    @Override
    public WorkTaskTypeDto unWrapDto() {
        return this;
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


}