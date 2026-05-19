package com.example.backend.service;

import com.example.backend.dto.HospitalDTO;
import com.example.backend.entity.Hospital;

import java.util.List;

public interface HospitalService {
    Hospital createHospital(String name, String address, String level, String phone);
    
    void initializeHospitals(List<Hospital> hospitals);
    
    long count();
    
    List<Hospital> findAll();
    
    List<HospitalDTO> getAllHospitals();
    
    HospitalDTO getHospitalById(Long id);
    
    List<HospitalDTO> searchHospitals(String name);
}
