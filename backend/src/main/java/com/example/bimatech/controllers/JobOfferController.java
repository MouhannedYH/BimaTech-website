package com.example.bimatech.controllers;


import com.example.bimatech.entities.JobOffer;
import com.example.bimatech.services.JobOfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-offers")
public class JobOfferController {

    private final JobOfferService jobOfferService;

    public JobOfferController(JobOfferService jobOfferService) {
        this.jobOfferService = jobOfferService;
    }

    @PostMapping
    public ResponseEntity<JobOffer> create(@RequestBody JobOffer offer) {
        return ResponseEntity.ok(jobOfferService.save(offer));
    }

    @GetMapping
    public ResponseEntity<List<JobOffer>> getAll() {
        return ResponseEntity.ok(jobOfferService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobOffer> getById(@PathVariable Long id) {
        return jobOfferService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        jobOfferService.delete(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<JobOffer> update(@PathVariable Long id, @RequestBody JobOffer updatedOffer) {
        return jobOfferService.findById(id)
                .map(existing -> {
                    updatedOffer.setId(existing.getId());
                    return ResponseEntity.ok(jobOfferService.save(updatedOffer));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/html")
    public ResponseEntity<String> getJobOffersHtml() {
        return ResponseEntity.ok(jobOfferService.generateHtmlForOffers());
    }
}
