import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

// Ajoute le jeton JWT à chaque requête et gère les erreurs 401 et 403
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith("/api/")) return next(req);
  const auth = inject(AuthService);
  const router = inject(Router);

  // ajouter l'en-tête Authorization si un jeton existe
  const token = req.url === "/api/auth/login" ? null : auth.getToken();
  const requete = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      // 401 : jeton absent ou expiré, retour à la connexion
      if (erreur.status === 401 && req.url !== "/api/auth/login") {
        auth.logout();
        router.navigate(['/login']);
      }
      // 403 : rôle insuffisant
      if (erreur.status === 403) {
        router.navigate(['/acces-refuse']);
      }
      return throwError(() => erreur);
    })
  );
};
