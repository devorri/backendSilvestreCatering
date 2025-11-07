package com.silvestre.web_applicationv1.Dto;

import lombok.Data;

@Data
public class StaffDTO {
    private Long staffId;
    private String name;
    private String role;
    private String category;
    private String avatarInitials;
    private String contactInfo;
    private Boolean isActive;
}