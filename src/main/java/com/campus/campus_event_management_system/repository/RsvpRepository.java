package com.campus.campus_event_management_system.repository;

import com.campus.campus_event_management_system.model.Rsvp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RsvpRepository extends JpaRepository<Rsvp, Long> {
    long countByEventId(Long eventId);
    boolean existsByEventIdAndUserId(Long eventId, Long userId);
    Optional<Rsvp> findByEventIdAndUserId(Long eventId, Long userId);
    List<Rsvp> findByEventId(Long eventId);
    List<Rsvp> findByUserId(Long userId);
}
