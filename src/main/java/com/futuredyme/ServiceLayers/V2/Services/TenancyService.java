package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Entities.Public.TenancyDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TenancyService {

    @PersistenceContext
    private final EntityManager entityManager;

    public static final String DATA_SCHEMA_PREFIX = "org_";


    public TenancyService(EntityManager entityManager) {

        this.entityManager = entityManager;


    }

    public Boolean checkSchemaNameAvailable(String schemaName) {
        if (!schemaName.startsWith(DATA_SCHEMA_PREFIX)) {
            return false;
        }

        String sql = "SELECT schema_name FROM information_schema.schemata WHERE schema_name = :schemaName";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("schemaName", schemaName);

        List<?> result = query.getResultList();

        return result.isEmpty();
    }

    public TenancyDto createSchema(String schemaName, String userId) {
        System.out.println(schemaName);
        System.out.println(userId);
        return null;
    }
}
