package com.futuredyme.Development;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Utils.ExhuastiveIterativeCombinatorial;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.Utils.generatePersons;

public class TestingCombinatorialDesign {
    public static void main(String[] args) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year groups.
        EnglishSchoolSystemYearGroups year7Group = EnglishSchoolSystemYearGroups.YEAR_7;

        // Loop length control.
        int numberOfPersonsPerYear = 180;
        List<Person> year7Persons = generatePersons(numberOfPersonsPerYear, randomNameGenerator);

        Set<Person> personSet = year7Persons.stream().limit(5).collect(Collectors.toSet());

        ExhuastiveIterativeCombinatorial<Person> personCombinatorial = new ExhuastiveIterativeCombinatorial<>(personSet);

        while(personCombinatorial.hasNextCombination()) {
            System.out.println("Next set: \n |-|-|-|-| \n" );
            System.out.println(personCombinatorial.getNextCombination());
            System.out.println("\n |-|-|-|-| \n" );
        }


    }
}
