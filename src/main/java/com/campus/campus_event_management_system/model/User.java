package com.campus.campus_event_management_system.model;

import jakarta.persistence.*;

// Each @Entity class becomes a table in MySQL. Each field becomes a column.
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // MySQL numbers the rows automatically
    private Long id;
    private String name;
    @Column(unique = true)
    private String studentId;
    @Column(unique = true)
    private String email;
    private String password;
    private String role;          // "student" or "admin"

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
