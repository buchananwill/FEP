package com.futuredyme.ServiceLayers.Repositories.Interface;

import com.futuredyme.Entities.Interfaces.Nameable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;

@NoRepositoryBean
public interface NameSearchRepository<Entity extends Nameable, IdType> extends JpaRepository<Entity, IdType> {

    List<Entity> findByNameLikeIgnoreCase(String name);
}
