package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Person.PersonName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonNameRepository extends JpaRepository<PersonName, Long> {

    Optional<PersonName> findByValue(String value);
}