import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { LoginComponent } from './pages/login.component';
import { LayoutComponent } from './pages/layout.component';
import { DashboardComponent } from './pages/dashboard.component';
import { ResourceComponent } from './pages/resource.component';
import { DeniedComponent } from './pages/denied.component';
const roles=['ROLE_ADMIN','ROLE_ENSEIGNANT','ROLE_ETUDIANT'];
export const routes: Routes = [
 {path:'login',component:LoginComponent},
 {path:'acces-refuse',component:DeniedComponent},
 {path:'',component:LayoutComponent,canActivate:[authGuard,roleGuard],data:{roles},children:[
   {path:'dashboard',component:DashboardComponent},
   {path:'workspace/:key',component:ResourceComponent},
   {path:'',pathMatch:'full',redirectTo:'dashboard'}
 ]},
 {path:'**',redirectTo:'dashboard'}
];
