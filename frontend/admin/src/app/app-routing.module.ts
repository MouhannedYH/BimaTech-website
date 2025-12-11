import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { AuthGuard } from './guards/auth.guard';
import { AddEditJobOfferComponent } from './pages/add-edit-job-offer/add-edit-job-offer.component';
import { JobOffersListComponent } from './pages/job-offers-list/job-offers-list.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'add-offer', component: AddEditJobOfferComponent, canActivate: [AuthGuard] },
  { path: 'edit-offer/:id', component: AddEditJobOfferComponent, canActivate: [AuthGuard] },
  { path: 'offers', component: JobOffersListComponent }, // Nouvelle route publique
  { path: '**', redirectTo: 'login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}