package com.silvestre.web_applicationv1.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.silvestre.web_applicationv1.entity.Booking;
import com.silvestre.web_applicationv1.entity.Quotation;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByQuotation(Quotation quotation);
}
