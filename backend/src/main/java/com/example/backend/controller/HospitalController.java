package com.example.backend.controller;

import com.example.backend.dto.HospitalDTO;
import com.example.backend.service.HospitalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
public class HospitalController {

    private static final Logger logger = LoggerFactory.getLogger(HospitalController.class);

    private final HospitalService hospitalService;

    @Autowired
    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @GetMapping
    public ResponseEntity<List<HospitalDTO>> getAllHospitals() {
        logger.info("获取所有医院列表");
        List<HospitalDTO> hospitals = hospitalService.getAllHospitals();
        return ResponseEntity.ok(hospitals);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalDTO> getHospitalById(@PathVariable Long id) {
        logger.info("获取医院详情: {}", id);
        HospitalDTO hospital = hospitalService.getHospitalById(id);
        return ResponseEntity.ok(hospital);
    }

    @GetMapping("/search")
    public ResponseEntity<List<HospitalDTO>> searchHospitals(@RequestParam String name) {
        logger.info("搜索医院: {}", name);
        List<HospitalDTO> hospitals = hospitalService.searchHospitals(name);
        return ResponseEntity.ok(hospitals);
    }
}