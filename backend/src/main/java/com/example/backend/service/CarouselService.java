package com.example.backend.service;

import com.example.backend.entity.Carousel;

import java.util.List;

public interface CarouselService {
    Carousel createCarousel(Carousel carousel);
    
    void initializeCarousels(List<Carousel> carousels);
    
    long count();
    
    List<Carousel> findAll();
    
    List<Carousel> getEnabledCarousels();
    
    List<Carousel> getAllCarousels();
    
    Carousel getCarouselById(Long id);
    
    Carousel updateCarousel(Long id, Carousel carousel);
    
    void deleteCarousel(Long id);
}
