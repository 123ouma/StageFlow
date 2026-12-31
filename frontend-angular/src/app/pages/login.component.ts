import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
@Component({imports:[ReactiveFormsModule],template:`
<div class="login-layout"><section class="login-intro"><div class="brand large"><span class="brand-mark">S</span> StageFlow</div><div><span class="eyebrow">SUIVI PÉDAGOGIQUE</span><h1>Un stage, un parcours, un suivi.</h1><p>Retrouvez votre espace de travail et les étapes de votre stage.</p></div><small>Institut International de Technologie</small></section><section class="login-panel"><form (ngSubmit)="submit()" [formGroup]="form" class="login-form"><div class="brand mobile"><span class="brand-mark">S</span> StageFlow</div><h2>Connexion</h2><p>Connectez-vous à votre espace.</p><label>Identifiant<input formControlName="username" autocomplete="username" placeholder="Votre identifiant"></label><label>Mot de passe<input type="password" formControlName="password" autocomplete="current-password" placeholder="Votre mot de passe"></label>@if(error){<div class="notice error" role="alert">{{error}}</div>}<button class="primary" [disabled]="form.invalid || loading">{{ loading ? 'Connexion…' : 'Se connecter' }}</button></form></section></div>`})
export class LoginComponent {
 private auth=inject(AuthService); private router=inject(Router);
 form=new FormGroup({username:new FormControl('',{nonNullable:true,validators:Validators.required}),password:new FormControl('',{nonNullable:true,validators:Validators.required})});loading=false;error='';
 submit(){if(this.loading||this.form.invalid)return;this.loading=true;this.error='';this.auth.login(this.form.controls.username.value,this.form.controls.password.value).subscribe({next:()=>{this.form.controls.password.reset();this.router.navigate(['/dashboard']);},error:err=>{this.loading=false;this.error=err.status===401?'Identifiants incorrects.':err.status===0?'Serveur indisponible. Vérifiez le backend.':'Connexion impossible.';}});}
}
