import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

// Vérifie le rôle demandé dans la route, par exemple : data: { roles: ['ROLE_ADMIN'] }
export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const rolesAutorises = (route.data['roles'] as string[] | undefined) ?? [];

  return auth.hasAnyRole(rolesAutorises) ? true : router.createUrlTree(['/acces-refuse']);
};
