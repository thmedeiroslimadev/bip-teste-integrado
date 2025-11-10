import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { BeneficiosListComponent } from './pages/beneficios-list/beneficios-list.component';
import { BeneficioFormComponent } from './pages/beneficio-form/beneficio-form.component';
import { TransferComponent } from './pages/transfer/transfer.component';

@NgModule({
  declarations: [
    AppComponent,
    BeneficiosListComponent,
    BeneficioFormComponent,
    TransferComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
