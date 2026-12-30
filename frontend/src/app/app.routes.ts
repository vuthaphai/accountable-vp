import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { OrganizationsComponent } from './pages/organizations/organizations';
import { ContactsComponent } from './pages/contacts/contacts';
import { DealsComponent } from './pages/deals/deals';
import { PipelineComponent } from './pages/pipeline/pipeline';

export const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'organizations', component: OrganizationsComponent },
  { path: 'contacts', component: ContactsComponent },
  { path: 'deals', component: DealsComponent },
  { path: 'pipeline', component: PipelineComponent },
  { path: '**', redirectTo: '' }
];
