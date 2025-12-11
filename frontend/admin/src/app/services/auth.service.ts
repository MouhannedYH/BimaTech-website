import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private apiUrl = 'http://localhost:8089/bimatech/api/auth';
  private tokenSubject = new BehaviorSubject<string | null>(null);

  constructor(private http: HttpClient) {
    const token = localStorage.getItem('token');
    if (token) this.tokenSubject.next(token);
  }

  // 🔹 REGISTER
  register(user: { username: string; email: string; password: string }): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/register`, user);
  }

  // 🔹 LOGIN (Admin uniquement)
  login(credentials: { email: string; password: string }): Observable<{ token: string, user: any }> {
    return this.http.post<{ token: string, user: any }>(`${this.apiUrl}/login`, credentials)
      .pipe(
        tap(res => {
          this.setToken(res.token);
          localStorage.setItem('userProfile', JSON.stringify(res.user));
        })
      );
  }

  // 🔹 GOOGLE LOGIN
  googleLogin(tokenId: string): Observable<{ token: string, user: any }> {
    return this.http.post<{ token: string, user: any }>(`${this.apiUrl}/oauth2/google`, { tokenId })
      .pipe(
        tap(res => {
          this.setToken(res.token);
          localStorage.setItem('userProfile', JSON.stringify(res.user));
        })
      );
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('userProfile');
    this.tokenSubject.next(null);
  }

  setToken(token: string): void {
    localStorage.setItem('token', token);
    this.tokenSubject.next(token);
  }

  getToken(): string | null {
    return this.tokenSubject.value;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getTokenObservable(): Observable<string | null> {
    return this.tokenSubject.asObservable();
  }

  getUserProfile(): any {
    const profile = localStorage.getItem('userProfile');
    return profile ? JSON.parse(profile) : null;
  }
}
