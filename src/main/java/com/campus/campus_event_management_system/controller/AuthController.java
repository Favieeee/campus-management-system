package com.campus.campus_event_management_system.controller;

import com.campus.campus_event_management_system.model.User;
import com.campus.campus_event_management_system.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Register, login, admin login, logout. "Logged in" = the user is stored in the HttpSession.
@Controller
public class AuthController {

    private final UserRepository users;

    public AuthController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @GetMapping("/admin/login")
    public String adminLoginPage() { return "admin-login"; }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email, @RequestParam("password") String password,
                        HttpSession session, RedirectAttributes flash) {
        String error = check(email, password, "student", session);
        if (error != null) {
            flash.addFlashAttribute("error", error);
            return "redirect:/login";
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam("email") String email, @RequestParam("password") String password,
                             HttpSession session, RedirectAttributes flash) {
        String error = check(email, password, "admin", session);
        if (error != null) {
            flash.addFlashAttribute("error", error);
            return "redirect:/admin/login";
        }
        return "redirect:/admin";
    }

    // Checks email + password + role. Returns an error message, or null (and logs the user in).
    private String check(String email, String password, String role, HttpSession session) {
        User user = users.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (user == null || !user.getPassword().equals(password)) return "Wrong email or password.";
        if (!user.getRole().equals(role)) return "This account cannot log in here.";
        session.setAttribute("user", user);
        return null;
    }

    @PostMapping("/register")
    public String register(@RequestParam("name") String name, @RequestParam("email") String email,
                           @RequestParam("studentId") String studentId, @RequestParam("password") String password,
                           HttpSession session, RedirectAttributes flash) {
        name = name.trim();
        email = email.trim().toLowerCase();
        studentId = studentId.trim();

        String error = null;
        if (name.isEmpty() || email.isEmpty() || studentId.isEmpty() || password.isEmpty()) error = "Please fill in every field.";
        else if (!email.contains("@")) error = "Please enter a valid email address.";
        else if (password.length() < 6) error = "Password must be at least 6 characters.";
        else if (users.existsByEmail(email)) error = "That email is already registered.";
        else if (users.existsByStudentId(studentId)) error = "That student ID is already registered.";
        if (error != null) {
            flash.addFlashAttribute("error", error);
            return "redirect:/register";
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setStudentId(studentId);
        user.setPassword(password);
        user.setRole("student");
        session.setAttribute("user", users.save(user));
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
