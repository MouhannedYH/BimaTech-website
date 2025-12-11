package com.example.bimatech.services;

import com.example.bimatech.entities.JobOffer;

import java.util.List;
import java.util.Optional;

public interface JobOfferService {
    JobOffer save(JobOffer offer);
    List<JobOffer> getAll();
    Optional<JobOffer> findById(Long id);
    void delete(Long id);
    String generateHtmlForOffers(); // Ajoutez cette ligne

}
