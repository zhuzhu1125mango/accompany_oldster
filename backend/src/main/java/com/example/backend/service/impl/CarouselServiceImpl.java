package com.example.backend.service.impl;

import com.example.backend.entity.Carousel;
import com.example.backend.repository.CarouselRepository;
import com.example.backend.service.CarouselService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CarouselServiceImpl implements CarouselService {

    private final CarouselRepository carouselRepository;

    @Autowired
    public CarouselServiceImpl(CarouselRepository carouselRepository) {
        this.carouselRepository = carouselRepository;
    }

    @Override
    public Carousel createCarousel(Carousel carousel) {
        return carouselRepository.save(carousel);
    }

    @Override
    public void initializeCarousels(List<Carousel> carousels) {
        List<Carousel> existingCarousels = carouselRepository.findAll();
        if (existingCarousels.isEmpty()) {
            for (Carousel carousel : carousels) {
                carouselRepository.save(carousel);
            }
        }
    }

    @Override
    public long count() {
        return carouselRepository.count();
    }

    @Override
    public List<Carousel> findAll() {
        return carouselRepository.findAll();
    }
    
    @Override
    public List<Carousel> getEnabledCarousels() {
        return carouselRepository.findByEnabledTrueOrderBySortOrderAsc();
    }
    
    @Override
    public List<Carousel> getAllCarousels() {
        return carouselRepository.findAllByOrderBySortOrderAsc();
    }
    
    @Override
    public Carousel getCarouselById(Long id) {
        return carouselRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("轮播图不存在: " + id));
    }
    
    @Override
    public Carousel updateCarousel(Long id, Carousel carousel) {
        Carousel existing = getCarouselById(id);
        if (carousel.getImageUrl() != null) {
            existing.setImageUrl(carousel.getImageUrl());
        }
        if (carousel.getTitle() != null) {
            existing.setTitle(carousel.getTitle());
        }
        if (carousel.getDescription() != null) {
            existing.setDescription(carousel.getDescription());
        }
        if (carousel.getLinkUrl() != null) {
            existing.setLinkUrl(carousel.getLinkUrl());
        }
        if (carousel.getSortOrder() != null) {
            existing.setSortOrder(carousel.getSortOrder());
        }
        if (carousel.getEnabled() != null) {
            existing.setEnabled(carousel.getEnabled());
        }
        return carouselRepository.save(existing);
    }
    
    @Override
    public void deleteCarousel(Long id) {
        Carousel carousel = getCarouselById(id);
        carouselRepository.delete(carousel);
    }
}
