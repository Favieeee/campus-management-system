package com.campus.campus_event_management_system.controller;

import com.campus.campus_event_management_system.model.Event;
import com.campus.campus_event_management_system.model.User;
import com.campus.campus_event_management_system.service.EventService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

// Pages for students: home, event details, RSVP, dashboard.
@Controller
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    // Homepage with search and filters, e.g. /?q=tech&category=Career&when=all
    @GetMapping("/")
    public String home(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "category", defaultValue = "") String category,
                       @RequestParam(name = "date", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam(name = "when", defaultValue = "upcoming") String when,
                       Model model) {
        // Model = the box of data we hand to the HTML page.
        model.addAttribute("events", service.search(q, category, date, when.equals("upcoming")));
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        model.addAttribute("date", date);
        model.addAttribute("when", when);
        return "index";            // -> templates/index.html
    }

    @GetMapping("/events/{id}")
    public String details(@PathVariable("id") Long id, HttpSession session, Model model) {
        Event event = service.get(id);
        if (event == null) return "redirect:/";
        User user = (User) session.getAttribute("user");
        model.addAttribute("event", event);
        model.addAttribute("hasRsvp", user != null && service.hasRsvp(id, user.getId()));
        return "event";
    }

    @PostMapping("/events/{id}/rsvp")
    public String rsvp(@PathVariable("id") Long id, HttpSession session, RedirectAttributes flash) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().equals("student")) {
            flash.addFlashAttribute("error", "Please log in as a student to RSVP.");
            return "redirect:/login";
        }
        String error = service.rsvp(id, user);
        if (error != null) flash.addFlashAttribute("error", error);
        else flash.addFlashAttribute("success", "You're in! Your RSVP is confirmed.");
        return "redirect:/events/" + id;      // redirect so refreshing the page doesn't RSVP again
    }

    @PostMapping("/events/{id}/cancel")
    public String cancel(@PathVariable("id") Long id,
                         @RequestParam(name = "from", defaultValue = "event") String from,
                         HttpSession session, RedirectAttributes flash) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        String error = service.cancel(id, user.getId());
        if (error != null) flash.addFlashAttribute("error", error);
        else flash.addFlashAttribute("success", "Your RSVP has been cancelled.");
        return from.equals("dashboard") ? "redirect:/dashboard" : "redirect:/events/" + id;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().equals("student")) return "redirect:/login";

        List<Event> mine = service.myEvents(user.getId());
        model.addAttribute("firstName", user.getName().split(" ")[0]);
        model.addAttribute("available", service.search("", "", null, true).size());
        model.addAttribute("myEvents", mine);
        model.addAttribute("upcoming", mine.stream().filter(e -> !e.isPast()).count());
        return "dashboard";
    }
}
