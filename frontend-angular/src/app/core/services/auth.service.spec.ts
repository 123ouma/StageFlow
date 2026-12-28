import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { authInterceptor } from '../interceptors/auth.interceptor';
import { authGuard } from '../guards/auth.guard';
import { roleGuard } from '../guards/role.guard';
import { ActivatedRouteSnapshot } from '@angular/router';

describe('StageFlow authentification CSR',()=>{
 let auth:AuthService, http:HttpTestingController,client:HttpClient,router:Router;
 beforeEach(()=>{
  TestBed.configureTestingModule({providers:[provideRouter([]),provideHttpClient(withInterceptors([authInterceptor])),provideHttpClientTesting()]});
  auth=TestBed.inject(AuthService);http=TestBed.inject(HttpTestingController);client=TestBed.inject(HttpClient);router=TestBed.inject(Router);
 });
 afterEach(()=>http.verify());
 function login(){
  auth.login('test-admin','test-only').subscribe();
  const req=http.expectOne('/api/auth/login');
  expect(req.request.headers.has('Authorization')).toBeFalse();
  expect(req.request.body).toEqual({username:'test-admin',password:'test-only'});
  req.flush({token:'unit-test-token',type:'Bearer',username:'test-admin',roles:['ROLE_ADMIN']});
 }
 it('connecte et conserve les rôles',()=>{login();expect(auth.isAuthenticated()).toBeTrue();expect(auth.hasAnyRole(['ROLE_ADMIN'])).toBeTrue();expect(auth.hasAnyRole(['ROLE_ETUDIANT'])).toBeFalse();});
 it('joint le Bearer aux API',()=>{login();client.get('/api/etudiants').subscribe();const req=http.expectOne('/api/etudiants');expect(req.request.headers.get('Authorization')).toBe('Bearer unit-test-token');req.flush([]);});
 it('ne communique pas le Bearer à un domaine tiers',()=>{login();client.get('https://example.test/data').subscribe();const req=http.expectOne('https://example.test/data');expect(req.request.headers.has('Authorization')).toBeFalse();req.flush({});});
 it('efface le token à la déconnexion',()=>{login();auth.logout();expect(auth.getToken()).toBeNull();expect(auth.isAuthenticated()).toBeFalse();});
 it('redirige le visiteur non connecté',()=>{const result=TestBed.runInInjectionContext(()=>authGuard({} as ActivatedRouteSnapshot,{} as any));expect(router.serializeUrl(result as any)).toBe('/login');});
 it('refuse un rôle inadéquat',()=>{login();const result=TestBed.runInInjectionContext(()=>roleGuard({data:{roles:['ROLE_ETUDIANT']}} as any,{} as any));expect(router.serializeUrl(result as any)).toBe('/acces-refuse');});
 it('efface la session lors d’un retour 401',()=>{login();spyOn(router,'navigate').and.resolveTo(true);client.get('/api/etudiants').subscribe({error:()=>{}});http.expectOne('/api/etudiants').flush({}, {status:401,statusText:'Unauthorized'});expect(auth.getToken()).toBeNull();expect(router.navigate).toHaveBeenCalledWith(['/login']);});
});
