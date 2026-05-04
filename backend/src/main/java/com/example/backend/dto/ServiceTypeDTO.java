package com.example.backend.dto;

import lombok.Data;

@Data
public class ServiceTypeDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer duration;
}