import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChangeDetectorRef } from '@angular/core';
import { ApiService, Contact } from '../../api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-header"><h1>Contacts</h1><button (click)="showForm=!showForm">Add contact</button></div>
    <div class="toolbar">
      <input [(ngModel)]="search" (ngModelChange)="load()" placeholder="Search contacts">
      <select [(ngModel)]="status" (ngModelChange)="load()"><option value="">All statuses</option><option>lead</option><option>qualified</option><option>customer</option></select>
    </div>
    <form *ngIf="showForm" class="panel form-grid" (ngSubmit)="create()">
      <input [(ngModel)]="draft.name" name="name" placeholder="Name" required>
      <input [(ngModel)]="draft.email" name="email" placeholder="Email">
      <input [(ngModel)]="draft.phone" name="phone" placeholder="Phone">
      <input [(ngModel)]="draft.jobTitle" name="jobTitle" placeholder="Job title">
      <select [(ngModel)]="draft.status" name="status"><option>lead</option><option>qualified</option><option>customer</option></select>
      <button type="submit">Save</button>
    </form>
    <div class="panel">
      <table><thead><tr><th>Name</th><th>Email</th><th>Job title</th><th>Status</th><th></th></tr></thead>
        <tbody><tr *ngFor="let item of rows"><td><strong>{{item.name}}</strong></td><td>{{item.email}}</td><td>{{item.jobTitle}}</td><td>{{item.status}}</td>
          <td><button class="danger" (click)="remove(item)">Delete</button></td></tr></tbody>
      </table>
    </div>
  `,
  styles: [`.form-grid { display:grid; grid-template-columns:repeat(3,1fr); gap:10px; margin-bottom:16px; }`]
})
export class ContactsComponent implements OnInit {
  rows: Contact[] = []; search = ''; status = ''; showForm = false;
  draft: Contact = { name: '', status: 'lead' };
  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}
  ngOnInit() { this.load(); }
  load() { this.api.contacts(this.search, this.status).subscribe(rows => { this.rows = rows; this.cdr.markForCheck(); }); }
  create() { this.api.createContact(this.draft).subscribe(() => { this.draft = { name: '', status: 'lead' }; this.showForm=false; this.load(); }); }
  remove(item: Contact) {
    if (item.id && confirm(`Delete ${item.name}? Linked activities will also be deleted.`)) this.api.deleteContact(item.id).subscribe(() => this.load());
  }
}
