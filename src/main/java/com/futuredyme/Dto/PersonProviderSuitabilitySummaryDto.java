package com.futuredyme.Dto;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.EntityViews.Party.PersonProviderSuitabilitySummary}
 */
public record PersonProviderSuitabilitySummaryDto(String firstName, String lastName, String providerRoleTypeName,
                                                  String workTypeCategory, String knowledgeDomainName,
                                                  String knowledgeLevelName, Float rating) implements Serializable {
}