package com.example.backend.service;

import com.example.backend.dto.HospitalDTO;

import java.util.List;

public interface HospitalService {
    List<HospitalDTO> getAllHospitals();
    HospitalDTO getHospitalById(Long id);
    List<HospitalDTO> searchHospitals(String name);
}