package com.example.backend.service.impl;

import com.example.backend.dto.HospitalDTO;
import com.example.backend.entity.Hospital;
import com.example.backend.repository.HospitalRepository;
import com.example.backend.service.HospitalService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HospitalServiceImpl implements HospitalService {

    private final HospitalRepository hospitalRepository;

    @Autowired
    public HospitalServiceImpl(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    @Override
    public List<HospitalDTO> getAllHospitals() {
        return hospitalRepository.findAllByOrderByNameAsc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public HospitalDTO getHospitalById(Long id) {
        Hospital hospital = hospitalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("医院不存在"));
        return convertToDTO(hospital);
    }

    @Override
    public List<HospitalDTO> searchHospitals(String name) {
        return hospitalRepository.findByNameContaining(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private HospitalDTO convertToDTO(Hospital hospital) {
        HospitalDTO dto = new HospitalDTO();
        BeanUtils.copyProperties(hospital, dto);
        return dto;
    }
}