package com.campus.campus_event_management_system.service;

import com.campus.campus_event_management_system.model.*;
import com.campus.campus_event_management_system.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// The service holds the "business rules": searching, RSVP rules, saving events.
@Service
public class EventService {

    private final EventRepository events;
    private final RsvpRepository rsvps;
    private final CategoryRepository categories;
    private final OrganizerRepository organizers;

    // Spring automatically passes in the repositories ("dependency injection").
    public EventService(EventRepository events, RsvpRepository rsvps,
                        CategoryRepository categories, OrganizerRepository organizers) {
        this.events = events;
        this.rsvps = rsvps;
        this.categories = categories;
        this.organizers = organizers;
    }

    // Count the RSVPs for an event and store the number inside the event.
    private Event withCount(Event event) {
        event.setAttendees((int) rsvps.countByEventId(event.getId()));
        return event;
    }

    public Event get(Long id) {
        return events.findById(id).map(this::withCount).orElse(null);
    }

    // Search by title/category/location, then apply the filters. Simple loop, easy to follow.
    public List<Event> search(String q, String category, LocalDate date, boolean upcomingOnly) {
        List<Event> result = new ArrayList<>();
        for (Event e : events.findAll(Sort.by("eventDate", "eventTime"))) {
            String categoryName = e.getCategory().getName();
            String text = (e.getTitle() + " " + categoryName + " " + e.getLocation()).toLowerCase();
            if (!q.isBlank() && !text.contains(q.trim().toLowerCase())) continue;
            if (!category.isEmpty() && !categoryName.equals(category)) continue;
            if (date != null && !e.getEventDate().equals(date)) continue;
            if (upcomingOnly && e.isPast()) continue;
            result.add(withCount(e));
        }
        return result;
    }

    public boolean hasRsvp(Long eventId, Long userId) {
        return rsvps.existsByEventIdAndUserId(eventId, userId);
    }

    // Returns an error message, or null if the RSVP worked.
    public String rsvp(Long eventId, User user) {
        Event event = get(eventId);
        if (event == null) return "Event not found.";
        if (event.isPast()) return "This event has already happened.";
        if (hasRsvp(eventId, user.getId())) return "You have already RSVP'd to this event.";
        if (event.isFull()) return "Sorry, this event is full.";

        Rsvp rsvp = new Rsvp();
        rsvp.setEvent(event);
        rsvp.setUser(user);
        rsvps.save(rsvp);
        return null;
    }

    public String cancel(Long eventId, Long userId) {
        Rsvp rsvp = rsvps.findByEventIdAndUserId(eventId, userId).orElse(null);
        if (rsvp == null) return "You have not RSVP'd to this event.";
        rsvps.delete(rsvp);
        return null;
    }

    // All events a student RSVP'd to, earliest first.
    public List<Event> myEvents(Long userId) {
        List<Event> mine = new ArrayList<>();
        for (Rsvp r : rsvps.findByUserId(userId)) mine.add(withCount(r.getEvent()));
        mine.sort((a, b) -> a.getEventDate().compareTo(b.getEventDate()));
        return mine;
    }

    public List<Rsvp> attendees(Long eventId) {
        return rsvps.findByEventId(eventId);
    }

    private boolean blank(String s) { return s == null || s.isBlank(); }

    // Create (id is null) or update (id exists). Returns an error message, or null if saved.
    public String save(Event form) {
        // The form sends category.id (a dropdown) and organizer.name (typed text).
        Category category = null;
        if (form.getCategory() != null && form.getCategory().getId() != null) {
            category = categories.findById(form.getCategory().getId()).orElse(null);
        }
        String organizerName = form.getOrganizer() == null ? "" : String.valueOf(form.getOrganizer().getName()).trim();

        if (blank(form.getTitle()) || category == null || form.getEventDate() == null
                || form.getEventTime() == null || blank(form.getLocation()) || organizerName.isEmpty()
                || blank(form.getDescription())) {
            return "Please fill in every required field.";
        }
        if (form.getMaxAttendees() != null && form.getMaxAttendees() < 1) {
            return "Maximum attendees must be at least 1 (or left empty).";
        }

        // Reuse the organizer if that name already exists, otherwise create a new one.
        final String name = organizerName;
        Organizer organizer = organizers.findByName(name).orElseGet(() -> {
            Organizer created = new Organizer();
            created.setName(name);
            return organizers.save(created);
        });

        Event target = form;
        if (form.getId() != null) {                       // editing: copy the new values onto the saved event
            target = events.findById(form.getId()).orElse(null);
            if (target == null) return "Event not found.";
            target.setTitle(form.getTitle().trim());
            target.setEventDate(form.getEventDate());
            target.setEventTime(form.getEventTime());
            target.setLocation(form.getLocation().trim());
            target.setDescription(form.getDescription().trim());
            target.setMaxAttendees(form.getMaxAttendees());
        }
        target.setCategory(category);
        target.setOrganizer(organizer);
        events.save(target);
        return null;
    }

    public void delete(Long id) {
        events.deleteById(id);          // its RSVPs are deleted too (cascade REMOVE in Event)
    }
}
