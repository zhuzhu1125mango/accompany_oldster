package com.example.backend.dto;

import lombok.Data;

@Data
public class HospitalDTO {
    private Long id;
    private String name;
    private String address;
    private String level;
    private String phone;
}