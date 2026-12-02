package com.campus.campus_event_management_system.repository;

import com.campus.campus_event_management_system.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository already gives us save, findById, findAll, deleteById and count.
public interface EventRepository extends JpaRepository<Event, Long> {
}
