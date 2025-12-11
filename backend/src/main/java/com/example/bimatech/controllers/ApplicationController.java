package com.example.bimatech.controllers;

import com.example.bimatech.entities.Application;
import com.example.bimatech.entities.JobOffer;
import com.example.bimatech.repository.JobOfferRepository;
import com.example.bimatech.services.ApplicationService;
import com.example.bimatech.security.JwtTokenUtil;

import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final JobOfferRepository jobOfferRepository;
    private final JwtTokenUtil jwtTokenUtil;

    private final Path uploadDir = Paths.get("uploads");

    public ApplicationController(ApplicationService applicationService, JobOfferRepository jobOfferRepository, JwtTokenUtil jwtTokenUtil) {
        this.applicationService = applicationService;
        this.jobOfferRepository = jobOfferRepository;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping(value = "/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> apply(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String phoneNumber,
            @RequestParam String country,
            @RequestParam Long jobOfferId,
            @RequestParam MultipartFile cv,
            @RequestParam(required = false) String message,
            HttpServletRequest request) throws IOException {

        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // Validation fichier
        String originalFilename = StringUtils.cleanPath(cv.getOriginalFilename());
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
        if (!Arrays.asList("pdf", "doc", "docx").contains(fileExtension.toLowerCase())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Only PDF, DOC and DOCX files are allowed"));
        }
        if (cv.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest().body(Map.of("message", "File size must be less than 5MB"));
        }

        // Sauvegarde fichier
        String filename = System.currentTimeMillis() + "_" + originalFilename;
        Path destination = uploadDir.resolve(filename);
        Files.copy(cv.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        // Récupérer l'offre
        JobOffer offer = jobOfferRepository.findById(jobOfferId)
                .orElseThrow(() -> new RuntimeException("Job offer not found"));

        // Sauvegarde application
        Application application = new Application();
        application.setFirstName(firstName);
        application.setLastName(lastName);
        application.setEmail(email);
        application.setPhoneNumber(phoneNumber);
        application.setCountry(country);
        application.setCvFileName(filename);
        application.setMessage(message);
        application.setAppliedAt(LocalDateTime.now());
        application.setJobOffer(offer);

        applicationService.save(application);

        // ✅ Envoi webhooks vers n8n AVEC L'ID DE LA CANDIDATURE
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Webhook pour l'email de confirmation
            String confirmWebhookUrl = "http://localhost:5678/webhook/confirm-application";
            Map<String, Object> confirmPayload = Map.of(
                    "firstName", firstName,
                    "lastName", lastName,
                    "email", email,
                    "jobTitle", offer.getTitle(),
                    "country", country
            );
            restTemplate.postForObject(confirmWebhookUrl, confirmPayload, String.class);

            // Webhook pour le traitement et filtrage - AJOUT DE applicationId
            String processWebhookUrl = "http://localhost:5678/webhook/process-application";

            // UTILISER HashMap AU LIEU DE Map.of() POUR ÉVITER LA LIMITE
            Map<String, Object> processPayload = new HashMap<>();
            processPayload.put("applicationId", application.getId());
            processPayload.put("firstName", firstName);
            processPayload.put("lastName", lastName);
            processPayload.put("email", email);
            processPayload.put("phoneNumber", phoneNumber);
            processPayload.put("country", country);
            processPayload.put("jobTitle", offer.getTitle());
            processPayload.put("requiredSkills", offer.getRequiredSkills());
            processPayload.put("cvFileName", filename);
            processPayload.put("message", message != null ? message : "");
            processPayload.put("appliedAt", LocalDateTime.now().toString());

            restTemplate.postForObject(processWebhookUrl, processPayload, String.class);

        } catch (Exception e) {
            System.err.println("Erreur webhook n8n: " + e.getMessage());
            // Ne pas interrompre le processus en cas d'erreur n8n
        }

        return ResponseEntity.ok(Map.of("message", "Application submitted successfully"));
    }

    /**
     * 📄 LISTER toutes les candidatures
     */
    @GetMapping
    public ResponseEntity<List<Application>> getAll() {
        return ResponseEntity.ok(applicationService.getAll());
    }

    /**
     * 🔎 RÉCUPÉRER une candidature par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Application> getById(@PathVariable Long id) {
        return applicationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 🗑️ SUPPRIMER une candidature
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/uploads/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        Path file = Paths.get("uploads").resolve(filename);
        Resource resource = new FileSystemResource(file);
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @PatchMapping("/{id}/match-score")
    public ResponseEntity<Application> updateMatchScore(
            @PathVariable Long id,
            @RequestParam Double score) {

        Application updatedApp = applicationService.updateMatchScore(id, score);
        return ResponseEntity.ok(updatedApp);
    }
}