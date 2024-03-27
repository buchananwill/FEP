package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Party.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationTypeRepository extends JpaRepository<OrganizationType, Long> {
}