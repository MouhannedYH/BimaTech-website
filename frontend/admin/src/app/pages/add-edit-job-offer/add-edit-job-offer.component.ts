import { Component, OnInit } from '@angular/core';
import { JobOfferService, JobOffer } from 'src/app/services/job-offer.service';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

@Component({
  selector: 'app-add-edit-job-offer',
  templateUrl: './add-edit-job-offer.component.html',
  styleUrls: ['./add-edit-job-offer.component.scss']
})
export class AddEditJobOfferComponent implements OnInit {
  jobForm: FormGroup;
  isEdit = false;
  isLoading = false;
  minDate = new Date().toISOString().split('T')[0];
  errorMessage = '';
  successMessage = '';

  constructor(
    private fb: FormBuilder,
    private jobService: JobOfferService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.jobForm = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(100)]],
      description: ['', [Validators.required, Validators.maxLength(1000)]],
      offerType: ['JOB', Validators.required],
      location: ['', Validators.required],
      requiredSkills: ['', Validators.required],
      startDate: ['', Validators.required],
      endDate: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.isLoading = true;
      this.jobService.getOfferById(+id).subscribe({
        next: (res) => {
          this.jobForm.patchValue({
            ...res,
            startDate: res.startDate?.split('T')[0],
            endDate: res.endDate?.split('T')[0]
          });
          this.isLoading = false;
        },
        error: () => {
          this.errorMessage = 'Erreur lors du chargement de l\'offre';
          this.isLoading = false;
        }
      });
    }
  }
navigateToJobOffers(): void {
  this.router.navigate(['/dashboard']); // <-- redirige directement vers dashboard
}


  save(): void {
    if (this.jobForm.invalid) {
      this.jobForm.markAllAsTouched();
      this.errorMessage = 'Veuillez remplir tous les champs obligatoires';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    this.successMessage = '';
    const offerData = this.jobForm.value;

    const saveOperation = this.isEdit && this.route.snapshot.paramMap.get('id')
      ? this.jobService.updateOffer(+this.route.snapshot.paramMap.get('id')!, offerData)
      : this.jobService.createOffer(offerData);

    saveOperation.subscribe({
  next: () => {
    this.successMessage = `Offre ${this.isEdit ? 'mise à jour' : 'créée'} avec succès`;
    setTimeout(() => {
      this.navigateToJobOffers(); // <-- retour dashboard
    }, 1500);
  },
  error: (err) => {
    this.errorMessage = err.error?.message || 'Une erreur est survenue lors de l\'enregistrement';
    this.isLoading = false;
  }
});

  }

  get f() { return this.jobForm.controls; }
}