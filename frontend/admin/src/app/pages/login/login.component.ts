import { Component, AfterViewInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent implements AfterViewInit {
  // LOGIN
  email = '';
  password = '';

  // REGISTER
  regUsername = '';
  regEmail = '';
  regPassword = '';

  // State
  loading = false;
  showPassword = false;
  errorMessage = '';
  successMessage = '';

  currentTab: 'login' | 'register' = 'login'; // onglet actif

  private googleClientId = '608183994693-ob6sqdevp1mao4jm84f1i9gs9i6voe4a.apps.googleusercontent.com';

  constructor(private auth: AuthService, private router: Router) {}

  ngAfterViewInit(): void {
    this.loadGoogleSDK().then(() => {
      const google = (window as any).google;
      google.accounts.id.initialize({
        client_id: this.googleClientId,
        callback: (response: any) => this.handleGoogleResponse(response)
      });
      google.accounts.id.renderButton(
        document.getElementById('googleBtn'),
        { theme: 'outline', size: 'large', width: 300 }
      );
    });
  }

  switchTab(tab: 'login' | 'register') {
    this.currentTab = tab;
    this.errorMessage = '';
    this.successMessage = '';
  }

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  // 🔹 LOGIN ADMIN
  login(): void {
    this.loading = true;
    this.errorMessage = '';
    this.auth.logout();

    this.auth.login({ email: this.email, password: this.password }).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/dashboard']); // Admin uniquement
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Login failed. Please try again.';
      }
    });
  }

  // 🔹 REGISTER USER
  register(): void {
    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.auth.register({
      username: this.regUsername,
      email: this.regEmail,
      password: this.regPassword
    }).subscribe({
      next: (res) => {
        this.loading = false;
        this.successMessage = res.message;
        // Reset form
        this.regUsername = '';
        this.regEmail = '';
        this.regPassword = '';
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Registration failed.';
      }
    });
  }

  // 🔹 GOOGLE LOGIN
  handleGoogleResponse(response: any): void {
    const tokenId = response.credential;
    this.auth.googleLogin(tokenId).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: (err) => this.errorMessage = 'Google login failed. Please try again.'
    });
  }

  private loadGoogleSDK(): Promise<void> {
    return new Promise((resolve, reject) => {
      if (document.getElementById('google-sdk')) { resolve(); return; }
      const script = document.createElement('script');
      script.id = 'google-sdk';
      script.src = 'https://accounts.google.com/gsi/client';
      script.async = true;
      script.defer = true;
      script.onload = () => resolve();
      script.onerror = () => reject('Failed to load Google SDK');
      document.body.appendChild(script);
    });
  }
}
