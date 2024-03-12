package com.futuredyme.Sandbox.CoreTypes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class KnowledgeDomainLimitReference {

    public Map<String, Integer> getInitialLimitMap() {
        return getStringIntegerMap(START_JSON);
    }

    public Map<String, Integer> getTargetLimitMap() {
        return getStringIntegerMap(TARGET_JSON);
    }

    private static Map<String, Integer> getStringIntegerMap(String jsonString) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(jsonString, new TypeReference<>() {
            });

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }



    @Bean
    public KnowledgeDomainLimitReference getInstance() {
        return new KnowledgeDomainLimitReference();
    }

    private static final String START_JSON = """
            {
              "Art": 3,
              "Biology": 5,
              "Chemistry": 5,
              "Classical Civ": 2,
              "Computing": 3,
              "Design and T": 4,
              "Drama": 5,
              "Economics": 3,
              "English": 7,
              "French": 4,
              "Form Period": 60,
              "Games": 10,
              "Geography": 5,
              "German": 4,
              "GP": 3,
              "History": 5,
              "Latin": 3,
              "Learning Development": 10,
              "Maths": 7,
              "Music": 4,
              "PE": 5,
              "PE as an Option": 5,
              "Philosophy": 3,
              "Physics": 5,
              "Private Study": 30,
              "RS": 5
            }
            """;

    private static final String TARGET_JSON = """
            {
              "Art": 3,
              "Biology": 5,
              "Chemistry": 5,
              "Classical Civ": 2,
              "Computing": 3,
              "Design and T": 4,
              "Drama": 5,
              "Economics": 3,
              "English": 5,
              "French": 3,
              "Form Period": 60,
              "Games": 10,
              "Geography": 4,
              "German": 3,
              "GP": 3,
              "History": 4,
              "Latin": 3,
              "Learning Development": 10,
              "Maths": 7,
              "Music": 2,
              "PE": 5,
              "PE as an Option": 1,
              "Philosophy": 3,
              "Physics": 5,
              "Private Study": 30,
              "RS": 3
            }
            """;
}
