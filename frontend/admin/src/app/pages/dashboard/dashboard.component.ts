import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Application, ApplicationService } from 'src/app/services/application.service';
import { JobOffer, JobOfferService } from 'src/app/services/job-offer.service';
import { AuthService } from 'src/app/services/auth.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  offers: JobOffer[] = [];
  applications: Application[] = [];
  isLoading = false;

  // Pagination
  offersPage = 1;
  offersPageSize = 5;
  applicationsPage = 1;
  applicationsPageSize = 5;

  showProfile = false;
  userProfile = { name: 'Admin', email: 'admin@example.com' }; // Remplacer par API si dispo

  Math: any = Math; // Important pour utiliser Math.ceil dans template

  constructor(
    private jobService: JobOfferService,
    private applicationService: ApplicationService,
    private auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
   this.userProfile = this.auth.getUserProfile() || { name: 'Admin', email: 'admin@example.com' };

    this.loadOffers();
    this.loadApplications();
  }

  loadOffers(): void {
    this.isLoading = true;
    this.jobService.getAllOffers().subscribe({
      next: (data) => {
        this.offers = data;
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }

  loadApplications(): void {
    this.applicationService.getAllApplications().subscribe({
      next: (data: Application[]) => this.applications = data,
      error: () => console.error('Erreur lors du chargement des candidatures')
    });
  }

  getOfferTypeLabel(type: string): string {
    switch(type) {
      case 'JOB': return 'Emploi';
      case 'STAGE': return 'Stage';
      case 'ALTERNANCE': return 'Alternance';
      default: return type;
    }
  }

  deleteOffer(id: number): void {
    if (confirm('Voulez-vous vraiment supprimer cette offre ?')) {
      this.jobService.deleteOffer(id).subscribe({
        next: () => this.loadOffers(),
        error: () => alert('Erreur lors de la suppression de l\'offre')
      });
    }
  }

  editOffer(offer: JobOffer): void {
    this.router.navigate(['/edit-offer', offer.id], { queryParams: { returnToDashboard: true } });
  }

  addOffer(): void {
    this.router.navigate(['/add-offer'], { queryParams: { returnToDashboard: true } });
  }

  toggleProfile(): void {
    this.showProfile = !this.showProfile;
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
  getPagesArray(totalItems: number, pageSize: number): number[] {
  const totalPages = Math.ceil(totalItems / pageSize);
  return Array.from({ length: totalPages }, (_, i) => i + 1);
}

}
