package com.desmond.mapeventsapp.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

//entities that can own events need this component
@Entity
@Data
@EqualsAndHashCode(of={"id", "eoName"})
@NoArgsConstructor
@AllArgsConstructor
@Inheritance(strategy = InheritanceType.JOINED)
public class EventOwner implements IEntity
{
    public EventOwner(String name)
    {
        this.eoName = name;
    }

    //need this because we have defined that the Event is the owning entity in the attending relationship
    //don't need this on the Event side because it happens automatically (since the Event is the owner)
    @PreRemove
    private void onRemove()
    {
        for(Event eventOwned : eventsOwned)
        {
            eventOwned.setOwner(null);
        }
    }

    @Override
    public String toString()
    {
        return eoName;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(updatable = false, nullable = false)
    protected Long id;

    public Long getId()
    {
        return id;
    }

    private String eoName;

    //with these current settings, all events owned by a eventOwner when the eventOwner is deleted will also be deleted
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    //@JsonBackReference(value = "eventsOwned")
    @JsonIgnore
    private List<Event> eventsOwned = new ArrayList<>();

    public void addEventOwned(Event event)
    {
        eventsOwned.add(event);
        event.setOwner(this);
    }
}
