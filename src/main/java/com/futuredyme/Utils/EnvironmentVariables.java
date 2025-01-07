package com.futuredyme.Utils;

import com.futuredyme.ServiceLayers.Config.Environment.EnvironmentVariableNotFoundException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Supplier;

@Component
public class EnvironmentVariables {

    // DB access
    private static final String DB_PASSWORD = "DB_PASSWORD";
    private static final String DB_USERNAME = "DB_USERNAME";
    private static final String DB_URL = "DB_URL";

    // Classpath resources
    private static final String DATA_MIGRATIONS = "MIGRATIONS";

    // Schema names
    private static final String DEFAULT_SCHEMA_NAME = "DEFAULT_SCHEMA_NAME";
    private static final String PUBLIC_SCHEMA = "PUBLIC_SCHEMA";

    // 1st Party API secrets
    private static final String JWT_SECRET = "JWT_SECRET";
    private static final String REFRESH_SECRET = "REFRESH_SECRET";
    private static final String CREATE_SCHEMA = "CREATE_SCHEMA";
    private static final String RETRIEVE_SCHEMA = "RETRIEVE_SCHEMA";

    // 3rd Party API secrets
    private static final String SEND_GRID_API_KEY = "SEND_GRID_API_KEY";
    private static final String SEND_GRID_INCOMING_KEY = "SEND_GRID_INCOMING_KEY";

    // Only used by the INIT Spring Profiles to load database content.
    private static final String INIT_TARGET_TEMPLATE = "init_target_template";

    @PostConstruct
    public void checkVariables() {
        List<Supplier<String>> requiredVariables = List.of(
                EnvironmentVariables::getDatabaseUsername,
                EnvironmentVariables::getDefaultSchemaName,
                EnvironmentVariables::getPublicSchemaName,
                EnvironmentVariables::getDatabasePassword,
                EnvironmentVariables::getSendGridKey,
                EnvironmentVariables::getDatabaseUrl,
                EnvironmentVariables::getRefreshKey,
                EnvironmentVariables::getSecretKey,
                EnvironmentVariables::getMigrations,
                EnvironmentVariables::getCreateSchemaSecret,
                EnvironmentVariables::getRetrieveSchemaSecret
        );
        requiredVariables.forEach(Supplier::get);
    }

    public static String getSecretKey() {
        return getVariable(JWT_SECRET);
    }

    public static String getRefreshKey() {
        return getVariable(REFRESH_SECRET);
    }

    public static Long getInitTargetTemplate() {
        return getParsedLong(INIT_TARGET_TEMPLATE);
    }

    public static String getDatabaseUsername() {
        return getVariable(DB_USERNAME);
    }

    public static String getDefaultSchemaName() {
        return getVariable(DEFAULT_SCHEMA_NAME);
    }

    public static String getPublicSchemaName() {
        return getVariable(PUBLIC_SCHEMA);
    }

    public static String getDatabasePassword() {
        return getVariable(DB_PASSWORD);
    }

    public static String getSendGridKey() {
        return getVariable(SEND_GRID_API_KEY);
    }

    public static String getDatabaseUrl() {
        return getVariable(DB_URL);
    }

    public static String getCreateSchemaSecret() {
        return getVariable(CREATE_SCHEMA);
    }

    public static String getRetrieveSchemaSecret() {
        return getVariable(RETRIEVE_SCHEMA);
    }

    public static String getEmailHookSecretKey() {
        return getVariable(SEND_GRID_INCOMING_KEY);
    }

    public static String getMigrations() {
        return getVariable(DATA_MIGRATIONS);
    }

    private static String getVariable(String variableName) {
        String apiKey = System.getenv(variableName);
        if (apiKey == null) {
            throw new EnvironmentVariableNotFoundException(variableName);
        }
        return apiKey;
    }

    private static long getParsedLong(String variable) {
        try {
            return Long.parseLong(getVariable(variable));
        } catch (NumberFormatException e) {
            String message = e.getMessage();
            throw new EnvironmentVariableNotFoundException("Variable " + variable + "  not able to parse to long: " + message);
        }
    }



}
