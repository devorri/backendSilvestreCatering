package com.silvestre.web_applicationv1.Dto;

import com.silvestre.web_applicationv1.entity.Booking;
import com.silvestre.web_applicationv1.entity.Payments;
import com.silvestre.web_applicationv1.entity.BookingStaffAssignment;
import com.silvestre.web_applicationv1.entity.Staff;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Collectors;
import java.util.List;

@Component
public class BookingMapper {

    public BookingDto toDTO(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingDto dto = new BookingDto();
        dto.setId(booking.getId());

        // User info with avatar
        if (booking.getUser() != null) {
            dto.setFullName(booking.getUser().getFirstname() + " " + booking.getUser().getLastname());
            dto.setUserEmail(booking.getUser().getEmail());
            dto.setAvatarUrl(booking.getUser().getAvatarUrl());
        }

        // Convert amounts from centavos to real value
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setAmountPaid(convertToRealValue(booking.getAmountPaid().longValueExact()));
        dto.setBalance(convertToRealValue(booking.getBalance().longValueExact()));

        // Basic info
        dto.setBookingStatus(booking.getBookingStatus());
        dto.setRequestedDate(booking.getRequestedDate());
        dto.setCreatedAt(booking.getCreatedAt());
        dto.setUpdatedAt(booking.getUpdatedAt());

        // Event description from quotation
        if (booking.getQuotation() != null) {
            dto.setEventDescription(booking.getQuotation().getEventType() + " Event");
        }

        // Payments - map from Payments entity
        if (booking.getPayments() != null) {
            dto.setPayments(booking.getPayments().stream()
                    .map(this::toPaymentDTO)
                    .collect(Collectors.toList()));
        }

        // ✅ ADD THIS: Staff assignments
        if (booking.getStaffAssignments() != null) {
            dto.setAssignedStaff(booking.getStaffAssignments().stream()
                    .map(this::toStaffDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public PaymentDto toPaymentDTO(Payments payment) {
        if (payment == null) {
            return null;
        }

        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());

        // Convert amounts from centavos to real value
        dto.setAmount(convertToRealValue(payment.getAmount()));
        dto.setFee(convertToRealValue(payment.getFee()));
        dto.setNetAmount(convertToRealValue(payment.getNetAmount()));

        // Payment info
        dto.setStatus(payment.getStatus());
        dto.setPaymentMethod(payment.getSourceType());
        dto.setTransactionId(payment.getPaymongoPaymentId());
        dto.setPaymentDate(payment.getPaidAt());
        dto.setCustomerName(payment.getCustomerName());
        dto.setCustomerEmail(payment.getCustomerEmail());
        dto.setDescription(payment.getDescription());
        dto.setCurrency(payment.getCurrency());

        return dto;
    }

    // ✅ ADD THIS: Convert staff assignment to StaffDTO
    private StaffDTO toStaffDTO(BookingStaffAssignment assignment) {
        if (assignment == null || assignment.getStaff() == null) {
            return null;
        }

        Staff staff = assignment.getStaff();
        StaffDTO dto = new StaffDTO();
        dto.setStaffId(staff.getStaffId());
        dto.setName(staff.getName());
        dto.setRole(staff.getRole());
        dto.setCategory(staff.getCategory());
        dto.setAvatarInitials(staff.getAvatarInitials());
        dto.setContactInfo(staff.getContactInfo());
        dto.setIsActive(staff.getIsActive());

        return dto;
    }

    private BigDecimal convertToRealValue(Long amountInCentavos) {
        if (amountInCentavos == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(amountInCentavos)
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);
    }
}