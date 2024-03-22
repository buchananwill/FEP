package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Party.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
}