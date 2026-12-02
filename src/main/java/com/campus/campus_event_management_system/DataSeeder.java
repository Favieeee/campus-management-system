package com.campus.campus_event_management_system;

import com.campus.campus_event_management_system.model.Category;
import com.campus.campus_event_management_system.model.Event;
import com.campus.campus_event_management_system.model.Organizer;
import com.campus.campus_event_management_system.model.Rsvp;
import com.campus.campus_event_management_system.model.User;
import com.campus.campus_event_management_system.repository.CategoryRepository;
import com.campus.campus_event_management_system.repository.EventRepository;
import com.campus.campus_event_management_system.repository.OrganizerRepository;
import com.campus.campus_event_management_system.repository.RsvpRepository;
import com.campus.campus_event_management_system.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// A CommandLineRunner runs once when the app starts. We use it to add sample data.
// Event dates are "days from today" so the sample events are always upcoming.
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final EventRepository events;
    private final RsvpRepository rsvps;
    private final CategoryRepository categories;
    private final OrganizerRepository organizers;

    public DataSeeder(UserRepository users, EventRepository events, RsvpRepository rsvps,
                      CategoryRepository categories, OrganizerRepository organizers) {
        this.users = users;
        this.events = events;
        this.rsvps = rsvps;
        this.categories = categories;
        this.organizers = organizers;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;          // data already exists, do nothing

        for (String name : List.of("Academic", "Technology", "Career", "Sports",
                "Entertainment", "Religious", "Social", "Other")) {
            Category c = new Category();
            c.setName(name);
            categories.save(c);
        }

        user("Campus Admin", "ADMIN001", "admin@campus.edu", "admin123", "admin");
        User favour = user("Favour Okoro", "VU2026001", "favour@example.com", "password123", "student");
        User amina = user("Amina Bello", "VU2026002", "amina@example.com", "password123", "student");
        User chidi = user("Chidi Eze", "VU2026003", "chidi@example.com", "password123", "student");
        User tola = user("Tola Adeyemi", "VU2026004", "tola@example.com", "password123", "student");
        User zainab = user("Zainab Musa", "VU2026005", "zainab@example.com", "password123", "student");

        Event workshop = event("Tech & Coding Workshop", "Technology", 5, 14, "ICT Hall", "Computer Science Society",
                "A beginner-friendly workshop where you build your first web page and learn how code becomes a real website. Bring a laptop. Snacks provided.", 100);
        Event career = event("Career Fair 2026", "Career", 9, 10, "Main Auditorium", "Career Services Office",
                "Meet recruiters from over 30 companies, drop off your CV and join short interview-practice sessions. Dress smart.", 500);
        Event game = event("Game Night", "Entertainment", 12, 18, "Student Union Lounge", "Gaming Club",
                "Board games, FIFA tournament and card games. Come alone or with friends and win small prizes.", 60);
        Event seminar = event("Entrepreneurship Seminar", "Career", 16, 11, "Business School Hall B", "Enactus Chapter",
                "Three young founders share how they started their businesses on campus and what they would do differently.", 150);
        Event sports = event("Interfaculty Sports Day", "Sports", 20, 9, "University Stadium", "Sports Directorate",
                "Football, relay races, volleyball and tug of war. Cheer for your faculty or join a team.", null);
        Event wellness = event("Mental Wellness Seminar", "Academic", 24, 15, "Health Centre Hall", "Counselling Unit",
                "Practical tips for managing exam stress, sleep and workload, followed by an open Q&A with counsellors.", 80);
        Event arts = event("Creative Arts Night", "Entertainment", 28, 19, "Amphitheatre", "Drama & Arts Club",
                "An evening of poetry, live music, dance and short plays performed by students.", 200);
        Event photo = event("Photography Workshop", "Social", 33, 13, "Art Studio 2", "Lens Society",
                "Learn composition and lighting basics, then go on a guided photo walk around campus.", 30);
        event("Student Leadership Conference", "Academic", 40, 9, "Senate Building", "Student Affairs",
                "A full day of talks and group sessions for current and aspiring student leaders.", 120);
        Event meetup = event("Developer Meetup", "Technology", -7, 16, "ICT Hall", "Computer Science Society",
                "Monthly meetup with lightning talks and project demos. This is a past event, so it only shows when 'All events' is selected.", 70);

        rsvp(workshop, favour); rsvp(career, favour); rsvp(game, favour); rsvp(meetup, favour);
        rsvp(workshop, amina); rsvp(career, amina); rsvp(sports, amina);
        rsvp(workshop, chidi); rsvp(game, chidi); rsvp(arts, chidi);
        rsvp(career, tola); rsvp(seminar, tola);
        rsvp(photo, zainab); rsvp(workshop, zainab); rsvp(wellness, zainab);
    }

    private User user(String name, String studentId, String email, String password, String role) {
        User u = new User();
        u.setName(name);
        u.setStudentId(studentId);
        u.setEmail(email);
        u.setPassword(password);
        u.setRole(role);
        return users.save(u);
    }

    private Event event(String title, String category, int daysFromToday, int hour, String location,
                        String organizer, String description, Integer max) {
        Event e = new Event();
        e.setTitle(title);
        e.setCategory(categories.findByName(category).orElseThrow());
        e.setEventDate(LocalDate.now().plusDays(daysFromToday));
        e.setEventTime(LocalTime.of(hour, 0));
        e.setLocation(location);
        e.setOrganizer(findOrCreateOrganizer(organizer));
        e.setDescription(description);
        e.setMaxAttendees(max);
        return events.save(e);
    }

    // Events run by the same club share one Organizer row.
    private Organizer findOrCreateOrganizer(String name) {
        return organizers.findByName(name).orElseGet(() -> {
            Organizer o = new Organizer();
            o.setName(name);
            return organizers.save(o);
        });
    }

    private void rsvp(Event event, User user) {
        Rsvp r = new Rsvp();
        r.setEvent(event);
        r.setUser(user);
        rsvps.save(r);
    }
}
