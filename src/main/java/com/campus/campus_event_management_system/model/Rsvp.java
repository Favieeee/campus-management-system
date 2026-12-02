package com.campus.campus_event_management_system.model;

import jakarta.persistence.*;

// One row = one student RSVP'd to one event.
@Entity
@Table(name = "rsvps",
       uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "user_id"}))  // no double RSVPs
public class Rsvp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many RSVPs belong to one event / one user. These become the foreign keys event_id and user_id.
    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private String status = "confirmed";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
