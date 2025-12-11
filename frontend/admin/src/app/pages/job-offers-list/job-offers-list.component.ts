import { Component, OnInit } from '@angular/core';
import { JobOffer, JobOfferService } from 'src/app/services/job-offer.service';

@Component({
  selector: 'app-job-offers-list',
  templateUrl: './job-offers-list.component.html',
  styleUrls: ['./job-offers-list.component.scss']
})
export class JobOffersListComponent implements OnInit {
  jobOffers: JobOffer[] = [];
  loading = true;
  error = '';

  constructor(private jobOfferService: JobOfferService) { }

  ngOnInit(): void {
    this.loadJobOffers();
  }

  loadJobOffers(): void {
    this.jobOfferService.getAllOffers().subscribe(
      (offers) => {
        this.jobOffers = offers;
        this.loading = false;
      },
      (error) => {
        this.error = 'Failed to load job offers. Please try again later.';
        this.loading = false;
        console.error('Error loading job offers:', error);
      }
    );
  }

  getOfferTypeLabel(offerType: string): string {
    switch (offerType) {
      case 'JOB': return 'Job';
      case 'STAGE': return 'Internship';
      case 'ALTERNANCE': return 'Apprenticeship';
      default: return offerType;
    }
  }
}