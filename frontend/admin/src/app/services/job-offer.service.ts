import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface JobOffer {
  id?: number;
  title: string;
  description: string;
  offerType: 'JOB' | 'STAGE' | 'ALTERNANCE';
  location: string;
  requiredSkills: string;
  startDate: string;
  endDate: string;
}

@Injectable({
  providedIn: 'root'
})
export class JobOfferService {
  private apiUrl = 'http://localhost:8089/bimatech/api/job-offers';

  constructor(private http: HttpClient) {}

  // ✅ Create offer
  createOffer(offer: JobOffer): Observable<JobOffer> {
    return this.http.post<JobOffer>(this.apiUrl, offer);
  }

  // ✅ Get all offers
  getAllOffers(): Observable<JobOffer[]> {
    return this.http.get<JobOffer[]>(this.apiUrl);
  }

  // ✅ Get offer by ID
  getOfferById(id: number): Observable<JobOffer> {
    return this.http.get<JobOffer>(`${this.apiUrl}/${id}`);
  }

  // ✅ Update offer
  updateOffer(id: number, offer: JobOffer): Observable<JobOffer> {
    return this.http.put<JobOffer>(`${this.apiUrl}/${id}`, offer);
  }

  // ✅ Delete offer
  deleteOffer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
  
}
