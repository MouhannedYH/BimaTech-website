package com.example.bimatech.services;

import com.example.bimatech.entities.Application;

import java.util.List;
import java.util.Optional;

public interface ApplicationService {
    Application save(Application application);
    List<Application> getAll();
    Optional<Application> findById(Long id);
    void delete(Long id);
    Application updateMatchScore(Long applicationId, Double matchScore);

}
