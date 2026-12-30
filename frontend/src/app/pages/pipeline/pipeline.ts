import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChangeDetectorRef } from '@angular/core';
import { CdkDragDrop, DragDropModule, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { ApiService, Deal } from '../../api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, DragDropModule],
  template: `
    <div class="page-header"><h1>Pipeline</h1><strong>{{openValue | currency:'USD':'symbol':'1.0-0'}} open</strong></div>
    <div class="board" cdkDropListGroup>
      <section class="column" *ngFor="let stage of stages">
        <header><strong>{{stage}}</strong><span>{{columnValue(stage) | currency:'USD':'symbol':'1.0-0'}} / {{columnExpected(stage) | currency:'USD':'symbol':'1.0-0'}}</span></header>
        <div class="cards" cdkDropList [cdkDropListData]="column(stage)" (cdkDropListDropped)="drop($event, stage)">
          <article class="card" *ngFor="let deal of column(stage)" cdkDrag [class.late]="isLate(deal)">
            <strong>{{deal.name}}</strong>
            <div>{{deal.valueUsd | currency:'USD':'symbol':'1.0-0'}} · {{deal.probability}}%</div>
          </article>
        </div>
        <button class="secondary add-card" (click)="addTo(stage)">+ Add deal</button>
      </section>
    </div>
  `,
  styles: [`
    .board { display:grid; grid-template-columns:repeat(6,minmax(150px,1fr)); gap:10px; overflow-x:auto; }
    .column { background:#e8eff0; border-radius:14px; padding:10px; min-height:520px; }
    .column header { display:grid; gap:6px; padding:4px 4px 10px; }
    .column header span { font-size:11px; color:#667b82; }
    .cards { min-height:420px; }
    .card { background:white; border-radius:10px; padding:12px; margin-bottom:8px; box-shadow:0 4px 14px rgba(7,59,76,.07); cursor:grab; }
    .card div { margin-top:8px; font:500 12px "JetBrains Mono", monospace; }
    .card.late { box-shadow:inset 4px 0 var(--highlight), 0 4px 14px rgba(7,59,76,.07); }
    .add-card { width:100%; }
  `]
})
export class PipelineComponent implements OnInit {
  stages = ['New','Qualified','Proposal','Negotiation','Won','Lost'];
  deals: Deal[] = [];
  openValue = 0;
  constructor(private api: ApiService, private cdr: ChangeDetectorRef) {}
  ngOnInit() { this.load(); }
  load() { this.api.deals().subscribe(rows => { this.deals = rows; this.openValue = rows.filter(d => d.stage !== 'Won' && d.stage !== 'Lost').reduce((sum,d) => sum + Number(d.valueUsd), 0); this.cdr.markForCheck(); }); }
  column(stage: string) { return this.deals.filter(deal => deal.stage === stage).sort((a,b) => (a.pipelinePosition ?? 0) - (b.pipelinePosition ?? 0)); }
  columnValue(stage: string) { return this.column(stage).filter(d => d.stage !== 'Won' && d.stage !== 'Lost').reduce((sum,d) => sum + Number(d.valueUsd), 0); }
  columnExpected(stage: string) { return this.column(stage).filter(d => d.stage !== 'Won' && d.stage !== 'Lost').reduce((sum,d) => sum + Number(d.valueUsd) * (d.probability ?? 0) / 100, 0); }
  isLate(deal: Deal) { return !!deal.expectedCloseDate && !['Won','Lost'].includes(deal.stage) && new Date(deal.expectedCloseDate) < new Date(); }
  drop(event: CdkDragDrop<Deal[]>, stage: string) {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      transferArrayItem(event.previousContainer.data, event.container.data, event.previousIndex, event.currentIndex);
    }
    const deal = event.container.data[event.currentIndex];
    if (deal?.id) this.api.moveDeal(deal.id, stage, event.currentIndex + 1).subscribe(() => this.load());
  }
  addTo(stage: string) {
    const name = prompt(`Deal name for ${stage}`);
    if (!name) return;
    const value = Number(prompt('Value in US dollars', '50000') ?? 0);
    this.api.createDeal({ name, stage, valueUsd: value, probability: this.defaultProbability(stage), pipelinePosition: this.column(stage).length + 1 }).subscribe(() => this.load());
  }
  defaultProbability(stage: string) {
    return ({New:10,Qualified:25,Proposal:50,Negotiation:75,Won:100,Lost:0} as any)[stage] ?? 10;
  }
}
