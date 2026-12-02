package com.campus.campus_event_management_system.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;

    // Many events belong to ONE category and ONE organizer (foreign keys category_id, organizer_id).
    @ManyToOne
    private Category category;

    // @DateTimeFormat tells Spring how to read the date/time typed into an HTML form.
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate eventDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime eventTime;

    private String location;
    @ManyToOne
    private Organizer organizer;
    @Column(length = 2000)
    private String description;
    private Integer maxAttendees;          // null = no limit

    // One event has many RSVPs. REMOVE means: deleting the event also deletes its RSVPs.
    @OneToMany(mappedBy = "event", cascade = CascadeType.REMOVE)
    private List<Rsvp> rsvps = new ArrayList<>();

    // @Transient = NOT stored in the database. We fill it in when we need to show the count.
    @Transient
    private int attendees;

    // Small helper methods the HTML pages use, e.g. ${event.past}
    public boolean isPast() { return eventDate != null && eventDate.isBefore(LocalDate.now()); }
    public boolean isFull() { return maxAttendees != null && attendees >= maxAttendees; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public LocalTime getEventTime() { return eventTime; }
    public void setEventTime(LocalTime eventTime) { this.eventTime = eventTime; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Organizer getOrganizer() { return organizer; }
    public void setOrganizer(Organizer organizer) { this.organizer = organizer; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getMaxAttendees() { return maxAttendees; }
    public void setMaxAttendees(Integer maxAttendees) { this.maxAttendees = maxAttendees; }
    public int getAttendees() { return attendees; }
    public void setAttendees(int attendees) { this.attendees = attendees; }
}
