package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

public record StudentDTO(Long id, String name, int yearGroup) {

    public static StudentDTO extractFromPerson(Person person, int yearGroup) {

        String subjectName = person.getPersonalName() + " " + person.getFamilyName();
        Long party_id = person.getParty_id();
        return new StudentDTO(party_id, subjectName, yearGroup);
    }

}
