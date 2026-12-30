import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChangeDetectorRef } from '@angular/core';
import { ApiService, Organization } from '../../api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-header"><h1>Organizations</h1><button (click)="showForm=!showForm">Add organization</button></div>
    <div class="toolbar"><input [(ngModel)]="search" (ngModelChange)="load()" placeholder="Search organizations"></div>
    <form *ngIf="showForm" class="panel form-grid" (ngSubmit)="create()">
      <input [(ngModel)]="draft.name" name="name" placeholder="Organization name" required>
      <input [(ngModel)]="draft.website" name="website" placeholder="Website">
      <input [(ngModel)]="draft.industry" name="industry" placeholder="Industry">
      <textarea [(ngModel)]="draft.notes" name="notes" placeholder="Notes"></textarea>
      <button type="submit">Save</button><button type="button" class="secondary" (click)="showForm=false">Cancel</button>
    </form>
    <div class="panel">
      <table><thead><tr><th>Name</th><th>Industry</th><th>Website</th><th></th></tr></thead>
        <tbody><tr *ngFor="let item of rows"><td><strong>{{item.name}}</strong></td><td>{{item.industry}}</td><td>{{item.website}}</td>
          <td><button class="danger" (click)="remove(item)">Delete</button></td></tr></tbody>
      </table>
    </div>
  `,
  styles: [`.form-grid { display:grid; grid-template-columns:1fr 1fr; gap:10px; margin-bottom:16px; } textarea { grid-column:1/-1; }`]
})
export class OrganizationsComponent implements OnInit {
  rows: Organization[] = [];
  search = '';
  showForm = false;
  draft: Organization = { name: '' };
  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}
  ngOnInit() { this.load(); }
  load() { this.api.organizations(this.search).subscribe(rows => { this.rows = rows; this.cdr.markForCheck(); }); }
  create() {
    this.api.createOrganization(this.draft).subscribe(() => { this.draft = { name: '' }; this.showForm = false; this.load(); });
  }
  remove(item: Organization) {
    if (item.id && confirm(`Delete ${item.name}? This also deletes linked contacts and deals.`)) {
      this.api.deleteOrganization(item.id).subscribe(() => this.load());
    }
  }
}
