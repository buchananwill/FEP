package com.futuredyme.Sandbox.JuddGenerators.Json;

import java.io.File;
import java.io.IOException;


public abstract class AbstractInitFromJson<T, U> implements InitFromJson<T, U> {

    protected abstract void processJsonFile (File jsonFile) throws IOException;

    @Override
    public void initEntitiesFromJson(String jsonFilePath) {
        try {
            // Replace with the path to your JSON file
            File jsonFile = new File(jsonFilePath);

            processJsonFile(jsonFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
