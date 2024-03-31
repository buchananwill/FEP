package com.futuredyme.Data.Generic.Roles.Party.Provider;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRoleTypeRepository extends JpaRepository<ProviderRoleType, Long> {
    ProviderRoleType findByName(String name);
}