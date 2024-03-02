package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Party.Party;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface PartyRepository extends JpaRepository<Party, Long> {



}