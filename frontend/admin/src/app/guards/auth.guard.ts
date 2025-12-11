import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(): boolean {
    if (!this.auth.isAuthenticated()) {
      this.router.navigate(['/login']);
      return false;
    }

    // Optionnel: tu peux décoder le token et vérifier le rôle ici
    const token = this.auth.getToken();
    const payload = token ? JSON.parse(atob(token.split('.')[1])) : null;
    const email = payload?.sub;

    // Pour plus de sécurité, tu peux appeler une API backend qui valide si l'utilisateur est ADMIN
    return true; // ici on suppose que seul un admin peut avoir le token
  }
}
