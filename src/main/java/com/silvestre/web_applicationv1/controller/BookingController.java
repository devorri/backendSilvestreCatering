package com.silvestre.web_applicationv1.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.data.domain.Page; // ✅ ADD THIS IMPORT
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController; // ✅ ADD THIS IMPORT

import com.silvestre.web_applicationv1.Dto.BookingDto;
import com.silvestre.web_applicationv1.Dto.StaffAssignmentRequest;
import com.silvestre.web_applicationv1.Dto.StaffDTO;
import com.silvestre.web_applicationv1.entity.Booking;
import com.silvestre.web_applicationv1.service.BookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<Page<BookingDto>> getBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) boolean includeStaff) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<BookingDto> bookings;
        
        if (includeStaff) {
            bookings = bookingService.getBookingsWithStaff(pageable);
        } else {
            bookings = bookingService.getBookings(pageable);
        }
        
        return ResponseEntity.ok(bookings);
    }

    @PostMapping("/{bookingId}/assign-staff")
    public ResponseEntity<Booking> assignStaffToBooking(
            @PathVariable Long bookingId,
            @RequestBody StaffAssignmentRequest request,
            Principal principal) {
        
        Booking updatedBooking = bookingService.assignStaffToBooking(
            bookingId, request.getStaffIds(), principal.getName());
        return ResponseEntity.ok(updatedBooking);
    }

    @GetMapping("/{bookingId}/staff")
    public ResponseEntity<List<StaffDTO>> getBookingStaff(@PathVariable Long bookingId) {
        List<StaffDTO> staff = bookingService.getAssignedStaffForBooking(bookingId);
        return ResponseEntity.ok(staff);
    }
}