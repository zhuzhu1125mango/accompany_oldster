package com.example.backend.controller;

import com.example.backend.dto.CarouselDTO;
import com.example.backend.entity.Carousel;
import com.example.backend.service.CarouselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/carousels")
public class CarouselController {

    private static final Logger logger = LoggerFactory.getLogger(CarouselController.class);

    private final CarouselService carouselService;

    @Autowired
    public CarouselController(CarouselService carouselService) {
        this.carouselService = carouselService;
    }

    @GetMapping
    public ResponseEntity<List<CarouselDTO>> getCarousels() {
        logger.info("获取轮播图列表");
        List<Carousel> carousels = carouselService.getEnabledCarousels();
        List<CarouselDTO> dtoList = carousels.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('system_admin', 'community_admin')")
    public ResponseEntity<List<CarouselDTO>> getAllCarousels() {
        logger.info("获取所有轮播图（管理员）");
        List<Carousel> carousels = carouselService.getAllCarousels();
        List<CarouselDTO> dtoList = carousels.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarouselDTO> getCarouselById(@PathVariable Long id) {
        logger.info("获取轮播图: {}", id);
        Carousel carousel = carouselService.getCarouselById(id);
        return ResponseEntity.ok(convertToDTO(carousel));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('system_admin', 'community_admin')")
    public ResponseEntity<CarouselDTO> createCarousel(@RequestBody CarouselDTO carouselDTO) {
        logger.info("创建轮播图: {}", carouselDTO.getTitle());
        Carousel carousel = convertToEntity(carouselDTO);
        Carousel savedCarousel = carouselService.createCarousel(carousel);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedCarousel));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('system_admin', 'community_admin')")
    public ResponseEntity<CarouselDTO> updateCarousel(@PathVariable Long id, @RequestBody CarouselDTO carouselDTO) {
        logger.info("更新轮播图: {}", id);
        Carousel carousel = convertToEntity(carouselDTO);
        Carousel updatedCarousel = carouselService.updateCarousel(id, carousel);
        return ResponseEntity.ok(convertToDTO(updatedCarousel));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('system_admin', 'community_admin')")
    public ResponseEntity<Void> deleteCarousel(@PathVariable Long id) {
        logger.info("删除轮播图: {}", id);
        carouselService.deleteCarousel(id);
        return ResponseEntity.noContent().build();
    }

    private CarouselDTO convertToDTO(Carousel carousel) {
        CarouselDTO dto = new CarouselDTO();
        BeanUtils.copyProperties(carousel, dto);
        return dto;
    }

    private Carousel convertToEntity(CarouselDTO dto) {
        Carousel carousel = new Carousel();
        BeanUtils.copyProperties(dto, carousel);
        return carousel;
    }
}