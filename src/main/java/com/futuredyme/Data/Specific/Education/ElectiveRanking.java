package com.futuredyme.Data.Specific.Education;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import jakarta.persistence.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RENAME TO: ServiceProductCycleSchemaOrder
 * */
@Entity
public class ElectiveRanking {
    @Id
    private UUID electiveRankingId;
    // Generically speaking, an order for a service product.

    @OneToMany(mappedBy = "electiveRanking", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.EAGER)
    private List<Elective> electives = new ArrayList<>();

    @OneToOne
    private Person consumer;

    public ElectiveRanking() {
        setElectiveRankingId(UUID.randomUUID());
    }

    public UUID getElectiveRankingId() {
        return electiveRankingId;
    }

    public void setElectiveRankingId(UUID electiveRankingId) {
        this.electiveRankingId = electiveRankingId;
    }

    public Person getConsumer() {
        return consumer;
    }

    public void setConsumer(Person consumer) {
        this.consumer = consumer;
    }

    public List<Elective> getElectives() {
        return electives;
    }

    public void setElectives(List<Elective> electives) {
        this.electives = electives;
        electives.sort(Comparator.comparing(Elective::getPreferencePosition));
    }

    public boolean addCourse(ServiceProductCycleSchema electiveServiceProductCycleSchema) {


        boolean noneMatch = electives.stream().noneMatch(elective -> elective.getCourse().equals(electiveServiceProductCycleSchema));

        if (noneMatch)  {
            Elective elective = new Elective();
            elective.setCourse(electiveServiceProductCycleSchema);
            elective.setElectiveRanking(this);
            electives.add(elective);
            return true;
        } else return false;
    }

    @PrePersist
    private void confirmSequencePositions() {
        electives.forEach(elective -> {
            elective.setElectiveRanking(this);
            int indexOf = electives.indexOf(elective);
            elective.setPreferencePosition(indexOf);
        });
    }

    public boolean removeCourse(ServiceProductCycleSchema electiveSubject) {
        Optional<Elective> any = electives.stream().filter(elective -> elective.getCourse().equals(electiveSubject)).findAny();
        if (any.isEmpty()) {
            return false;
        } else {
            Elective elective = any.get();
            return electives.remove(elective);
        }
    }

    public List<Elective> getListOfActiveElectives() {
        return electives.stream().filter(Elective::isActive).toList();
    }

    public boolean swapActiveElectives(int activeElectiveIndex, int inactiveElectiveIndex) {
        int size = electives.size();
        if (activeElectiveIndex >= size || inactiveElectiveIndex >= size) {
            throw new IllegalArgumentException("Elective index out of range: " + size);
        }
        Elective activeElective = electives.get(activeElectiveIndex);
        Elective inactiveElective = electives.get(inactiveElectiveIndex);
        if (activeElective.isActive() && !inactiveElective.isActive()) {
            activeElective.setActive(false);
            inactiveElective.setActive(true);
            return true;
        }
        return false;

    }

    public Set<Carousel> getSubscribedCarousels() {
        return electives.stream().map(Elective::getAssignedCarousel).collect(Collectors.toSet());
    }
}
