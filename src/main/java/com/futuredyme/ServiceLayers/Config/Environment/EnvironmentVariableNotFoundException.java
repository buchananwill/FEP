package com.futuredyme.ServiceLayers.Config.Environment;

public class EnvironmentVariableNotFoundException extends RuntimeException {

    public EnvironmentVariableNotFoundException(String variableName) {
        super("Variable not found in environment: " + variableName);
    }
}
