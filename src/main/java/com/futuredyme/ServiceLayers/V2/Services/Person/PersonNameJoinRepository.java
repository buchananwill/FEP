package com.futuredyme.ServiceLayers.V2.Services.Person;

import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PersonNameJoinRepository extends JpaRepository<PersonNameJoin, Long>, JpaSpecificationExecutor<PersonNameJoin> {
}