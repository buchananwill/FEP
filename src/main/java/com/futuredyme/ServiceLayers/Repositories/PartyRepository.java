package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Party;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartyRepository extends JpaRepository<Party, Long> {



}