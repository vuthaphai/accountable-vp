import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';

export interface Organization {
  id?: number; name: string; website?: string; industry?: string; notes?: string;
}
export interface Contact {
  id?: number; name: string; email?: string; phone?: string; jobTitle?: string;
  organizationId?: number; status: string;
}
export interface Deal {
  id?: number; name: string; organizationId?: number; mainContactId?: number;
  stage: string; valueUsd: number; probability?: number;
  expectedCloseDate?: string; actualCloseDate?: string; pipelinePosition?: number;
}
export interface Activity {
  id?: number; type: string; contactId?: number; dealId?: number;
  description: string; occurredAt?: string; followUpDate?: string; done?: boolean;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = '/api';
  constructor(private http: HttpClient) {}

  organizations(search = '') { return this.http.get<Organization[]>(`${this.base}/organizations`, { params: { search } }); }
  createOrganization(value: Organization) { return this.http.post<Organization>(`${this.base}/organizations`, value); }
  deleteOrganization(id: number) { return this.http.delete<void>(`${this.base}/organizations/${id}`); }

  contacts(search = '', status = '') {
    let params = new HttpParams().set('search', search);
    if (status) params = params.set('status', status);
    return this.http.get<Contact[]>(`${this.base}/contacts`, { params });
  }
  createContact(value: Contact) { return this.http.post<Contact>(`${this.base}/contacts`, value); }
  deleteContact(id: number) { return this.http.delete<void>(`${this.base}/contacts/${id}`); }

  deals(search = '', stage = '') {
    let params = new HttpParams().set('search', search);
    if (stage) params = params.set('stage', stage);
    return this.http.get<Deal[]>(`${this.base}/deals`, { params });
  }
  createDeal(value: Deal) { return this.http.post<Deal>(`${this.base}/deals`, value); }
  deleteDeal(id: number) { return this.http.delete<void>(`${this.base}/deals/${id}`); }
  moveDeal(id: number, stage: string, position: number) {
    return this.http.post<Deal>(`${this.base}/deals/${id}/move`, { stage, position });
  }

  dashboard() { return this.http.get<any>(`${this.base}/dashboard`); }
  followUps() { return this.http.get<Activity[]>(`${this.base}/follow-ups`); }
  markDone(id: number) { return this.http.post<Activity>(`${this.base}/activities/${id}/done`, {}); }
}
