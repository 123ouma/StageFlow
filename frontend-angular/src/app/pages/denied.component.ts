import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
@Component({imports:[RouterLink],template:'<div class="denied"><div class="card"><h1>Accès refusé</h1><p>Votre rôle ne vous permet pas de consulter cette page.</p><a class="primary" routerLink="/dashboard">Retour au tableau de bord</a></div></div>'})
export class DeniedComponent {}
