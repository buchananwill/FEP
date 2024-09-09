package com.futuredyme.Entities.Calendar;



import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "event_reason")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "reason", discriminatorType = DiscriminatorType.CHAR)
@DiscriminatorValue("A")
@Audited
public abstract class EventReason {

}
