package com.campus.campus_event_management_system.controller;

import com.campus.campus_event_management_system.model.Event;
import com.campus.campus_event_management_system.model.User;
import com.campus.campus_event_management_system.repository.RsvpRepository;
import com.campus.campus_event_management_system.repository.UserRepository;
import com.campus.campus_event_management_system.service.EventService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Admin pages: dashboard, create / edit / delete events, view attendees.
@Controller
public class AdminController {

    private final EventService service;
    private final UserRepository users;
    private final RsvpRepository rsvps;

    public AdminController(EventService service, UserRepository users, RsvpRepository rsvps) {
        this.service = service;
        this.users = users;
        this.rsvps = rsvps;
    }

    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return user != null && user.getRole().equals("admin");
    }

    // /admin shows the stats and the table. /admin?attendees=3 also shows event 3's attendee list.
    @GetMapping("/admin")
    public String dashboard(@RequestParam(name = "attendees", required = false) Long attendeesOf,
                            HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";

        List<Event> events = service.search("", "", null, false);
        model.addAttribute("events", events);
        model.addAttribute("totalEvents", events.size());
        model.addAttribute("totalStudents", users.countByRole("student"));
        model.addAttribute("totalRsvps", rsvps.count());
        model.addAttribute("upcomingEvents", events.stream().filter(e -> !e.isPast()).count());

        if (attendeesOf != null) {
            Event selected = service.get(attendeesOf);
            if (selected != null) {
                model.addAttribute("selected", selected);
                model.addAttribute("attendees", service.attendees(attendeesOf));
            }
        }
        return "admin-dashboard";
    }

    @GetMapping("/admin/events/new")
    public String newEvent(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("event", new Event());
        return "event-form";
    }

    @GetMapping("/admin/events/{id}/edit")
    public String editEvent(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        Event event = service.get(id);
        if (event == null) return "redirect:/admin";
        model.addAttribute("event", event);
        return "event-form";
    }

    // The form sends its fields; Spring fills them into an Event object automatically.
    @PostMapping("/admin/events/save")
    public String save(@ModelAttribute("event") Event event, BindingResult binding,
                       HttpSession session, Model model, RedirectAttributes flash) {
        if (!isAdmin(session)) return "redirect:/admin/login";

        String error = binding.hasErrors() ? "Please enter a valid date and time." : service.save(event);
        if (error != null) {
            model.addAttribute("error", error);
            return "event-form";         // show the form again with the message
        }
        flash.addFlashAttribute("success", event.getId() == null ? "Event created." : "Event updated.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/events/{id}/delete")
    public String delete(@PathVariable("id") Long id, HttpSession session, RedirectAttributes flash) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        service.delete(id);
        flash.addFlashAttribute("success", "Event deleted.");
        return "redirect:/admin";
    }
}
