import { Routes } from '@angular/router';
import { EventFormComponent } from './features/event-form/event-form.component';
import { HistoryComponent } from './features/history/history.component';
import { InconsistenciesComponent } from './features/inconsistencies/inconsistencies.component';
import { StockBalanceComponent } from './features/stock-balance/stock-balance.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'events' },
  { path: 'events', component: EventFormComponent },
  { path: 'balance', component: StockBalanceComponent },
  { path: 'history', component: HistoryComponent },
  { path: 'inconsistencies', component: InconsistenciesComponent },
  { path: '**', redirectTo: 'events' }
];
