package com.example.backend.initializer;

public interface DataInitializer {
    void initialize();
    
    String getInitializerName();
    
    boolean isEnabled();
}
