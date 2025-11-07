package com.silvestre.web_applicationv1.Dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.silvestre.web_applicationv1.enums.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookingDto {
    private Long id;
    private String fullName;
    private String userEmail;
    private String avatarUrl;
    private BookingStatus bookingStatus;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal balance;
    private LocalDateTime requestedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PaymentDto> payments;
    private String eventDescription;
    
    // ✅ ADD THIS: Staff assignments
    private List<StaffDTO> assignedStaff;

    // Helper methods for the frontend
    public int getPaymentPercentage() {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return amountPaid.divide(totalAmount, 2, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .intValue();
    }

    public boolean hasBalance() {
        return balance != null && balance.compareTo(BigDecimal.ZERO) > 0;
    }

    // ✅ ADD THIS: Helper method to check if staff are assigned
    public boolean hasAssignedStaff() {
        return assignedStaff != null && !assignedStaff.isEmpty();
    }

    // ✅ ADD THIS: Get assigned staff count
    public int getAssignedStaffCount() {
        return assignedStaff != null ? assignedStaff.size() : 0;
    }
}