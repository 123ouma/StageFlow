import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Row } from '../models/resources';
@Injectable({providedIn:'root'})
export class ResourceService {
 private http=inject(HttpClient);
 list(resource:string){return this.http.get<Row[]>('/api/'+resource);}
 create(resource:string,value:Row){return this.http.post<Row|null>('/api/'+resource,value);}
 update(resource:string,id:number,value:Row){return this.http.put<Row>('/api/'+resource+'/'+id,value);}
 remove(resource:string,id:number){return this.http.delete<void>('/api/'+resource+'/'+id);}
 validate(id:number){return this.http.post<Row>('/api/progressions/'+id+'/validation',null);}
 stats(){return this.http.get<Row>('/api/dashboard');}
 correction(id:number){return this.http.post<Row>('/api/progressions/'+id+'/correction',null);}
}
