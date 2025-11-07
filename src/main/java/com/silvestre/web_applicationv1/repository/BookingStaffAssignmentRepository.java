package com.silvestre.web_applicationv1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.silvestre.web_applicationv1.entity.BookingStaffAssignment;

@Repository
public interface BookingStaffAssignmentRepository extends JpaRepository<BookingStaffAssignment, Long> {
    List<BookingStaffAssignment> findByBookingId(Long bookingId);
    void deleteByBookingId(Long bookingId);
}