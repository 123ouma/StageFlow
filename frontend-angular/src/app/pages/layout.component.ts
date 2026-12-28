import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { RESOURCES } from '../core/models/resources';
@Component({imports:[RouterLink,RouterLinkActive,RouterOutlet],template:`
<div class="app-shell"><aside class="sidebar"><div class="brand"><span class="brand-mark">S</span> StageFlow</div><div class="menu-label">ESPACE DE TRAVAIL</div><nav><a routerLink="/dashboard" routerLinkActive="active">Vue d'ensemble</a>@for(r of links;track r.key){<a [routerLink]="['/workspace',r.key]" routerLinkActive="active">{{r.title}}</a>}</nav><div class="profile"><span class="avatar">{{auth.getUsername().slice(0,1).toUpperCase()}}</span><div><strong>{{auth.getUsername()}}</strong><small>{{roleLabel}}</small></div></div><button class="side-button" (click)="logout()">Se déconnecter</button></aside><div class="main-area"><header class="topbar"><span>Plateforme de suivi des stages</span><span class="role">{{roleLabel}}</span></header><main><router-outlet/></main></div></div>`})
export class LayoutComponent {
 auth=inject(AuthService);private router=inject(Router);
 get links(){return RESOURCES.filter(r=>this.auth.hasAnyRole(r.roles));}
 get roleLabel(){return this.auth.getRoles().map(r=>({'ROLE_ADMIN':'Administrateur','ROLE_ENSEIGNANT':'Enseignant','ROLE_ETUDIANT':'Étudiant'}[r]??r)).join(' · ');}
 logout(){this.auth.logout();this.router.navigate(['/login']);}
}
