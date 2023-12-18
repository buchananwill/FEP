package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Objects;

@NamedEntityGraph(
        name = PersonNameJoin.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "person", subgraph = "person.subgraph"),
                @NamedAttributeNode(value = "personName", subgraph = "subgraph.personName"),
                @NamedAttributeNode(value = "nameOrdinal")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.personName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "value")
                        }
                ),
                @NamedSubgraph(
                        name = "person.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )

        }
)


@Entity
@Table(name = AcademicConstants.PERSONNAMEJOIN_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_personnamejoin_person_id", columnNames = {"person_id", "name_ordinal"})
})
@NamedQueries({
        @NamedQuery(name = PersonNameJoin.FIND_BY_PERSON_ID_AND_NAME_ORDINAL_SET, query = "select p from PersonNameJoin p join Person per on per = p.person where per.id in :idSet and p.nameOrdinal in :nameOrdinalSet"),
        @NamedQuery(name = "PersonNameJoin.findByPersonName_ValueIgnoreCaseAndPerson_Id", query = "select p from PersonNameJoin p where upper(p.personName.value) like upper(:value) and p.nameOrdinal in :ordinalSet")
})
public class PersonNameJoin {
    public static final String FIND_BY_PERSON_ID_AND_NAME_ORDINAL_SET = "PersonNameJoin.findByPerson_IdAndNameOrdinalSet";
    public static final String GRAPH = "graph.personNameJoin";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.REMOVE})
    @JoinColumn(name = "person_id")
    private Person person;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "person_name_id", nullable = false)
    private PersonName personName;

    @Column(name = "name_ordinal", nullable = false)
    @JdbcTypeCode(SqlTypes.SMALLINT)
    private Integer nameOrdinal;

    public PersonNameJoin(PersonName personName, Person person, int nameOrdinal) {
        this.personName = personName;
        this.person = person;
        this.nameOrdinal = nameOrdinal;
    }

    protected PersonNameJoin() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(person, personName, nameOrdinal);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PersonNameJoin that)) return false;
        return Objects.equals(person, that.getPerson()) && Objects.equals(personName, that.getPersonName()) && Objects.equals(nameOrdinal, that.getNameOrdinal());
    }

    public Person getPerson() {
        return person;
    }

    public PersonName getPersonName() {
        return personName;
    }

    public Integer getNameOrdinal() {
        return nameOrdinal;
    }

    public void setNameOrdinal(Integer nameOrdinal) {
        this.nameOrdinal = nameOrdinal;
    }

    public void setPersonName(PersonName personName) {
        this.personName = personName;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
