import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ChangeDetectorRef } from '@angular/core';
import { ApiService, Activity } from '../../api.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-header"><h1>Dashboard</h1></div>
    <div class="metric-grid">
      <div class="metric"><div class="metric-label">Open pipeline</div><div class="metric-value">{{ openValue | currency:'USD':'symbol':'1.0-0' }}</div></div>
      <div class="metric"><div class="metric-label">Expected revenue</div><div class="metric-value">{{ expectedValue | currency:'USD':'symbol':'1.0-0' }}</div></div>
      <div class="metric"><div class="metric-label">Won revenue</div><div class="metric-value">{{ wonValue | currency:'USD':'symbol':'1.0-0' }}</div></div>
    </div>
    <div class="dashboard-grid">
      <section class="panel chart-panel">
        <h2>Pipeline</h2>
        <div class="pipeline-bars">
          <div *ngFor="let stage of stages" class="bar-row">
            <span>{{stage.name}}</span><div class="bar"><i [style.width.%]="stage.percent"></i></div>
            <strong>{{stage.value | currency:'USD':'symbol':'1.0-0'}}</strong>
          </div>
        </div>
      </section>
      <section class="panel">
        <h2>Follow-ups</h2>
        <div *ngFor="let item of followUps" class="follow-up">
          <div><strong>{{item.description}}</strong><small>{{item.followUpDate}}</small></div>
          <button class="secondary" (click)="markDone(item)">Done</button>
        </div>
        <p *ngIf="followUps.length === 0">No open follow-ups.</p>
      </section>
    </div>
  `,
  styles: [`
    .dashboard-grid { display:grid; grid-template-columns:2fr 1fr; gap:16px; margin-top:16px; }
    h2 { margin-top:0; } .pipeline-bars { display:grid; gap:12px; }
    .bar-row { display:grid; grid-template-columns:100px 1fr 100px; align-items:center; gap:10px; }
    .bar { height:12px; background:#edf2f3; border-radius:99px; overflow:hidden; }
    .bar i { display:block; height:100%; background:var(--primary); border-radius:99px; }
    .bar-row:nth-child(2) i { background:var(--secondary); } .bar-row:nth-child(3) i { background:var(--tertiary); }
    .follow-up { display:flex; justify-content:space-between; align-items:center; border-top:1px solid #edf2f3; padding:10px 0; }
    .follow-up small { display:block; color:#667b82; margin-top:4px; }
  `]
})
export class DashboardComponent implements OnInit {
  openValue = 0; expectedValue = 0; wonValue = 0; followUps: Activity[] = [];
  stages: Array<{name:string,value:number,percent:number}> = [];
  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}
  ngOnInit() {
    this.api.dashboard().subscribe(data => {
      this.openValue = data.openValue ?? 0; this.expectedValue = data.expectedValue ?? 0; this.wonValue = data.wonValue ?? 0;
      const deals = data.deals ?? [];
      const names = ['New','Qualified','Proposal','Negotiation','Won','Lost'];
      const values = names.map(name => deals.filter((deal:any) => deal.stage === name).reduce((sum:number, deal:any) => sum + Number(deal.valueUsd), 0));
      const max = Math.max(...values, 1);
      this.stages = names.map((name,index) => ({ name, value: values[index], percent: values[index] / max * 100 }));
      this.cdr.markForCheck();
    });
    this.api.followUps().subscribe(items => { this.followUps = items; this.cdr.markForCheck(); });
  }
  markDone(item: Activity) { if (item.id) this.api.markDone(item.id).subscribe(() => this.followUps = this.followUps.filter(x => x.id !== item.id)); }
}
