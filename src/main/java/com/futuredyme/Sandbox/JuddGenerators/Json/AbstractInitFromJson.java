package com.futuredyme.Sandbox.JuddGenerators.Json;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;


public abstract class AbstractInitFromJson<T, U> implements InitFromJson<T, U> {

    protected abstract void processJsonFile (InputStream jsonStream) throws IOException;

    @Override
    public void initEntitiesFromJson(String jsonClassPath) {
        try (InputStream resourceStream = getClass().getClassLoader().getResourceAsStream(jsonClassPath)) {
            if (resourceStream == null) {
                throw new IOException("Resource not found: " + jsonClassPath);
            }

            // Use the InputStream directly, or wrap it in a Reader if needed
            processJsonFile(resourceStream);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
