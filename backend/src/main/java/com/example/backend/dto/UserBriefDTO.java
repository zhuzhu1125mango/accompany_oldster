package com.example.backend.dto;

import lombok.Data;

@Data
public class UserBriefDTO {
    private Long id;
    private String username;
    private String name;
    private String phone;
    private String email;
    private Integer age;
    private String gender;
}