package com.silvestre.web_applicationv1.Dto;

import java.util.List;

import lombok.Data;

@Data
public class StaffAssignmentRequest {
    private List<Long> staffIds;
    private String notes;
}