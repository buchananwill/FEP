package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Entities.Public.TenancyDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TenancyService {

    // Define the regex pattern
    private static final Pattern SCHEMA_NAME_PATTERN = Pattern.compile("^org_[A-Za-z0-9_]*$");

    // Method to validate schema name
    public boolean isValidSchemaName(String schemaName) {
        Matcher matcher = SCHEMA_NAME_PATTERN.matcher(schemaName);
        return matcher.matches();
    }

    @PersistenceContext
    private final EntityManager entityManager;

    public static final String DATA_SCHEMA_PREFIX = "org_";


    public TenancyService(EntityManager entityManager) {

        this.entityManager = entityManager;

    }

    public Boolean checkSchemaNameAvailable(String schemaName) {
        if (!isValidSchemaName(schemaName)) {
            return false;
        }

        String sql = "SELECT schema_name FROM information_schema.schemata WHERE schema_name = :schemaName";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("schemaName", schemaName);

        List<?> result = query.getResultList();

        return result.isEmpty();
    }

    @Transactional
    public TenancyDto createSchema(String schemaName, String email) {
        if (isValidSchemaName(schemaName)) {
        String sql = "CREATE SCHEMA " + schemaName;

        Query query = entityManager.createNativeQuery(sql);

        Object singleResult = query.executeUpdate();

        return null;

        } else {
            throw new IllegalArgumentException("Schema name invalid");
        }

    }
}
