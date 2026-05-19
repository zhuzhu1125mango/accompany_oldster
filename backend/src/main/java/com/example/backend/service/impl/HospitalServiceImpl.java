package com.example.backend.service.impl;

import com.example.backend.dto.HospitalDTO;
import com.example.backend.entity.Hospital;
import com.example.backend.repository.HospitalRepository;
import com.example.backend.service.HospitalService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class HospitalServiceImpl implements HospitalService {

    private final HospitalRepository hospitalRepository;

    @Autowired
    public HospitalServiceImpl(HospitalRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    @Override
    public Hospital createHospital(String name, String address, String level, String phone) {
        Hospital hospital = new Hospital();
        hospital.setName(name);
        hospital.setAddress(address);
        hospital.setLevel(level);
        hospital.setPhone(phone);
        return hospitalRepository.save(hospital);
    }

    @Override
    public void initializeHospitals(List<Hospital> hospitals) {
        List<Hospital> existingHospitals = hospitalRepository.findAll();
        if (existingHospitals.isEmpty()) {
            for (Hospital hospital : hospitals) {
                hospitalRepository.save(hospital);
            }
        }
    }

    @Override
    public long count() {
        return hospitalRepository.count();
    }

    @Override
    public List<Hospital> findAll() {
        return hospitalRepository.findAll();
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
            .orElseThrow(() -> new RuntimeException("医院不存在: " + id));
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
