import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BeneficiosListComponent } from './pages/beneficios-list/beneficios-list.component';
import { BeneficioFormComponent } from './pages/beneficio-form/beneficio-form.component';
import { TransferComponent } from './pages/transfer/transfer.component';

const routes: Routes = [
  { path: '', redirectTo: 'beneficios', pathMatch: 'full' },
  { path: 'beneficios', component: BeneficiosListComponent },
  { path: 'beneficios/novo', component: BeneficioFormComponent },
  { path: 'beneficios/transferencia', component: TransferComponent },
  { path: '**', redirectTo: 'beneficios' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
