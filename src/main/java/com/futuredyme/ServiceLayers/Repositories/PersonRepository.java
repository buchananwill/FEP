package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Person.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
}