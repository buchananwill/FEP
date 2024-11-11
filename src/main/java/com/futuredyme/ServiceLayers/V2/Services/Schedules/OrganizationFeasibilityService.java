package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.DataSummaries.OrganizationLeafCycleSubspanGroupFeasibilityDto;
import com.futuredyme.Dto.DataSummaries.OrganizationLeafTotalAllocationFeasibilityDto;
import com.futuredyme.Dto.mapping.OrganizationLeafCycleSubspanGroupFeasibilityMapper;
import com.futuredyme.Dto.mapping.OrganizationLeafTotalAllocationFeasibilityMapper;
import com.futuredyme.ServiceLayers.Repositories.OrganizationLeafCycleSubspanGroupFeasibilityRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationLeafTotalAllocationFeasibilityRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizationFeasibilityService {


    private final OrganizationLeafTotalAllocationFeasibilityRepository organizationLeafTotalAllocationFeasibilityRepository;
    private final OrganizationLeafTotalAllocationFeasibilityMapper organizationLeafTotalAllocationFeasibilityMapper;
    private final OrganizationLeafCycleSubspanGroupFeasibilityRepository organizationLeafCycleSubspanGroupFeasibilityRepository;
    private final OrganizationLeafCycleSubspanGroupFeasibilityMapper organizationLeafCycleSubspanGroupFeasibilityMapper;

    public OrganizationFeasibilityService(OrganizationLeafTotalAllocationFeasibilityRepository organizationLeafTotalAllocationFeasibilityRepository,
                                          OrganizationLeafTotalAllocationFeasibilityMapper organizationLeafTotalAllocationFeasibilityMapper,
                                          OrganizationLeafCycleSubspanGroupFeasibilityRepository organizationLeafCycleSubspanGroupFeasibilityRepository,
                                          OrganizationLeafCycleSubspanGroupFeasibilityMapper organizationLeafCycleSubspanGroupFeasibilityMapper) {
        this.organizationLeafTotalAllocationFeasibilityRepository = organizationLeafTotalAllocationFeasibilityRepository;
        this.organizationLeafTotalAllocationFeasibilityMapper = organizationLeafTotalAllocationFeasibilityMapper;
        this.organizationLeafCycleSubspanGroupFeasibilityRepository = organizationLeafCycleSubspanGroupFeasibilityRepository;
        this.organizationLeafCycleSubspanGroupFeasibilityMapper = organizationLeafCycleSubspanGroupFeasibilityMapper;
    }

    public List<OrganizationLeafTotalAllocationFeasibilityDto> getTotalAllocations(Long cycleId) {
        return organizationLeafTotalAllocationFeasibilityRepository.findById_CycleId(cycleId)
                .stream()
                .map(organizationLeafTotalAllocationFeasibilityMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<OrganizationLeafCycleSubspanGroupFeasibilityDto> getCycleSubspanGroupAllocations(Long cycleId, Long organizationId) {
        return organizationLeafCycleSubspanGroupFeasibilityRepository.findById_CycleIdAndId_OrganizationId(cycleId, organizationId)
                .stream()
                .map(organizationLeafCycleSubspanGroupFeasibilityMapper::toDto)
                .collect(Collectors.toList());
    }
}
