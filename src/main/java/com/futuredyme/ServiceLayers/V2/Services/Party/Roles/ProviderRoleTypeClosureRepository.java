package com.futuredyme.ServiceLayers.V2.Services.Party.Roles;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeClosure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProviderRoleTypeClosureRepository extends JpaRepository<ProviderRoleTypeClosure, Long>, JpaSpecificationExecutor<ProviderRoleTypeClosure>{
}