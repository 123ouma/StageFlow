import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { ResourceService } from '../core/services/resource.service';
import { RESOURCES, Row } from '../core/models/resources';
@Component({imports:[RouterLink],template:`
<section class="page-title"><div><p class="eyebrow">TABLEAU DE BORD</p><h1>Bonjour, {{auth.getUsername()}}</h1><p>Accédez aux fonctionnalités de votre espace.</p></div></section>
<section class="stat-grid">@for(item of statItems;track item.key){@if(stats?.[item.key]!=null){<article class="card stat"><span>{{item.label}}</span><strong>{{stats?.[item.key] ?? '—'}}</strong></article>}}</section>@if(error){<div class="notice">{{error}}</div>}
<h2>Mes fonctionnalités</h2><div class="module-grid">@for(r of links;track r.key){<a class="card module" [routerLink]="['/workspace',r.key]"><strong>{{r.title}}</strong><span>Ouvrir l'espace →</span></a>}</div>`})
export class DashboardComponent implements OnInit {
 auth=inject(AuthService);private api=inject(ResourceService);stats:Row|null=null;error='';
 admin=this.auth.hasAnyRole(['ROLE_ADMIN']); links=RESOURCES.filter(r=>this.auth.hasAnyRole(r.roles));
 statItems=[{key:'nombreEtudiants',label:'Étudiants'},{key:'nombreEnseignants',label:'Enseignants'},{key:'nombreEntreprises',label:'Entreprises'},{key:'nombreStages',label:'Stages'},{key:'stagesEnCours',label:'Stages en cours'},{key:'stagesTermines',label:'Stages terminés'},{key:'nombreReunions',label:'Réunions'},{key:'nombreObservations',label:'Observations'},{key:'nombreProgressions',label:'Progressions'},{key:'nombreLivrables',label:'Livrables'}];
 ngOnInit(){this.api.stats().subscribe({next:r=>this.stats=r,error:()=>this.error='Statistiques indisponibles.'});}
}
