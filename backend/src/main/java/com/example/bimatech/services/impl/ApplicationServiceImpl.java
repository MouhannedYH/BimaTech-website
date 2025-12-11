package com.example.bimatech.services.impl;

import com.example.bimatech.entities.Application;
import com.example.bimatech.repository.ApplicationRepository;
import com.example.bimatech.services.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationServiceImpl(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Override
    public Application save(Application application) {
        return applicationRepository.save(application);
    }

    @Override
    public List<Application> getAll() {
        return applicationRepository.findAll();

    }

    @Override
    public Optional<Application> findById(Long id) {
        return applicationRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        applicationRepository.deleteById(id);

    }

    @Override
    public Application updateMatchScore(Long applicationId, Double matchScore) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found with ID: " + applicationId));
        application.setMatchScore(matchScore);
        return applicationRepository.save(application);
    }


}
