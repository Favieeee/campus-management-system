package com.campus.campus_event_management_system.controller;

import com.campus.campus_event_management_system.model.Category;
import com.campus.campus_event_management_system.model.User;
import com.campus.campus_event_management_system.repository.CategoryRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

// Adds these two values to EVERY page, so the navbar and forms can use them.
@ControllerAdvice
public class GlobalModel {

    private final CategoryRepository categoryRepository;

    public GlobalModel(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        return (User) session.getAttribute("user");      // null when nobody is logged in
    }

    @ModelAttribute("categories")
    public List<Category> categories() {
        return categoryRepository.findAll();
    }
}
