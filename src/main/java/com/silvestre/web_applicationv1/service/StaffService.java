package com.silvestre.web_applicationv1.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.silvestre.web_applicationv1.entity.Staff;
import com.silvestre.web_applicationv1.repository.StaffRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StaffService {
    private final StaffRepository staffRepository;

    public List<Staff> getAllActiveStaff() {
        return staffRepository.findByIsActiveTrue();
    }

    public Staff getStaffById(Long staffId) {
        return staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found with id: " + staffId));
    }
}