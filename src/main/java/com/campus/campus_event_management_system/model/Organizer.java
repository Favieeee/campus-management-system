package com.campus.campus_event_management_system.model;

import jakarta.persistence.*;

// A club or office that runs events, e.g. Computer Science Society. Many events can share one organizer.
@Entity
@Table(name = "organizers")
public class Organizer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
