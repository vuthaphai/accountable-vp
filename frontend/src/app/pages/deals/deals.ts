import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChangeDetectorRef } from '@angular/core';
import { ApiService, Deal } from '../../api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-header"><h1>Deals</h1><button (click)="showForm=!showForm">Add deal</button></div>
    <div class="toolbar"><input [(ngModel)]="search" (ngModelChange)="load()" placeholder="Search deals"></div>
    <form *ngIf="showForm" class="panel form-grid" (ngSubmit)="create()">
      <input [(ngModel)]="draft.name" name="name" placeholder="Deal name" required>
      <select [(ngModel)]="draft.stage" name="stage"><option>New</option><option>Qualified</option><option>Proposal</option><option>Negotiation</option><option>Won</option><option>Lost</option></select>
      <input [(ngModel)]="draft.valueUsd" name="valueUsd" type="number" placeholder="Value USD">
      <input [(ngModel)]="draft.expectedCloseDate" name="closeDate" type="date">
      <button type="submit">Save</button>
    </form>
    <div class="panel">
      <table><thead><tr><th>Deal</th><th>Stage</th><th>Value</th><th>Probability</th><th>Close date</th><th></th></tr></thead>
        <tbody><tr *ngFor="let item of rows"><td><strong>{{item.name}}</strong></td><td>{{item.stage}}</td><td>{{item.valueUsd | currency:'USD':'symbol':'1.0-0'}}</td><td>{{item.probability}}%</td><td [class.late]="isLate(item)">{{item.expectedCloseDate}}</td>
          <td><button class="danger" (click)="remove(item)">Delete</button></td></tr></tbody>
      </table>
    </div>
  `,
  styles: [`.form-grid { display:grid; grid-template-columns:repeat(4,1fr); gap:10px; margin-bottom:16px; } .late { color:var(--highlight); font-weight:700; }`]
})
export class DealsComponent implements OnInit {
  rows: Deal[] = []; search = ''; showForm = false;
  draft: Deal = { name: '', stage: 'New', valueUsd: 0 };
  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}
  ngOnInit() { this.load(); }
  load() { this.api.deals(this.search).subscribe(rows => { this.rows = rows; this.cdr.markForCheck(); }); }
  create() { this.api.createDeal(this.draft).subscribe(() => { this.draft = { name: '', stage: 'New', valueUsd: 0 }; this.showForm=false; this.load(); }); }
  isLate(item: Deal) { return item.expectedCloseDate && !['Won','Lost'].includes(item.stage) && new Date(item.expectedCloseDate) < new Date(); }
  remove(item: Deal) {
    if (item.id && confirm(`Delete ${item.name}? Linked activities and timeline entries will also be deleted.`)) this.api.deleteDeal(item.id).subscribe(() => this.load());
  }
}
