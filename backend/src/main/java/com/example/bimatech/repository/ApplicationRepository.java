package com.example.bimatech.repository;

import com.example.bimatech.entities.Application;
import com.example.bimatech.entities.JobOffer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobOffer(JobOffer offer);
}
