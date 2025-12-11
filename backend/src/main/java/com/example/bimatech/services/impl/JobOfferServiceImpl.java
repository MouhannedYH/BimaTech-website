package com.example.bimatech.services.impl;

import com.example.bimatech.entities.Application;
import com.example.bimatech.entities.JobOffer;
import com.example.bimatech.repository.ApplicationRepository;
import com.example.bimatech.repository.JobOfferRepository;
import com.example.bimatech.services.JobOfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobOfferServiceImpl implements JobOfferService {

    private final JobOfferRepository jobOfferRepository;
    private final ApplicationRepository applicationRepository;

    public JobOfferServiceImpl(JobOfferRepository jobOfferRepository, ApplicationRepository applicationRepository) {
        this.jobOfferRepository = jobOfferRepository;
        this.applicationRepository = applicationRepository;
    }

    @Override
    public JobOffer save(JobOffer offer) {
        return jobOfferRepository.save(offer);

    }

    @Override
    public List<JobOffer> getAll() {
        return jobOfferRepository.findAll();
    }

    @Override
    public Optional<JobOffer> findById(Long id) {
        return jobOfferRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        JobOffer offer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Offre introuvable"));

        // 🔹 Détacher les candidatures associées
        List<Application> apps = applicationRepository.findByJobOffer(offer);
        for (Application app : apps) {
            app.setJobOffer(null);
            applicationRepository.save(app);
        }

        // 🔹 Supprimer ensuite l'offre
        jobOfferRepository.delete(offer);
    }

    @Override
    public String generateHtmlForOffers() {
        List<JobOffer> offers = this.getAll();
        StringBuilder htmlBuilder = new StringBuilder();

        htmlBuilder.append("<div class=\"job-offers-container\">");

        for (JobOffer offer : offers) {
            htmlBuilder.append(String.format(
                    "<div class=\"job-card\">" +
                            "  <h3>%s</h3>" +
                            "  <p class=\"job-type\">%s</p>" +
                            "  <p class=\"location\"><i class=\"bi bi-geo-alt\"></i> %s</p>" +
                            "  <div class=\"job-description\">%s</div>" +
                            "  <div class=\"skills\"><strong>Skills:</strong> %s</div>" +
                            "  <div class=\"dates\">" +
                            "    <span><strong>Start:</strong> %s</span>" +
                            "    <span><strong>End:</strong> %s</span>" +
                            "  </div>" +
                            "  <button class=\"apply-button\" data-job-id=\"%d\">Apply Now</button>" +
                            "</div>",
                    offer.getTitle(),
                    getOfferTypeLabel(String.valueOf(offer.getOfferType())),
                    offer.getLocation(),
                    offer.getDescription(),
                    offer.getRequiredSkills(),
                    offer.getStartDate(),
                    offer.getEndDate(),
                    offer.getId()
            ));
        }

        htmlBuilder.append("</div>");
        return htmlBuilder.toString();
    }

    private String getOfferTypeLabel(String offerType) {
        switch (offerType) {
            case "JOB": return "Full-time";
            case "STAGE": return "Internship";
            case "ALTERNANCE": return "Apprenticeship";
            default: return offerType;
        }
    }
}
