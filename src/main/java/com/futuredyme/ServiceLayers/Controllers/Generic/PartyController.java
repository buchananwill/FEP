package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Database.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationDto;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/parties")
@Profile(PartyController.UPDATE_ACADEMIC)
public class PartyController {

    public static final String UPDATE_ACADEMIC = "update-academic";
    private final OrganizationRepository organizationRepository;

    public PartyController(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    @GetMapping(value = "/organizations")
    public List<OrganizationDto> getAll() {
        return organizationRepository.findAll().stream().map(OrganizationDto::extract).toList();
    }
}
