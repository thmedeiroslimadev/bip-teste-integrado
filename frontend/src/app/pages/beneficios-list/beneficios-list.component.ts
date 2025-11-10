import { Component, OnInit } from '@angular/core';
import { Beneficio } from '../../models/beneficio.model';
import { BeneficioService } from '../../services/beneficio.service';

interface HealthStatus {
  status: string;
  ejb: string;
  wildfly: string;
  message: string;
}

@Component({
  selector: 'app-beneficios-list',
  templateUrl: './beneficios-list.component.html',
  styleUrls: ['./beneficios-list.component.scss']
})
export class BeneficiosListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  selected?: Beneficio;
  health?: HealthStatus;
  loading = false;
  error?: string;

  constructor(private readonly beneficioService: BeneficioService) { }

  ngOnInit(): void {
    this.fetchHealth();
    this.loadBeneficios();
  }

  fetchHealth(): void {
    this.beneficioService.getHealth().subscribe({
      next: (data) => this.health = data,
      error: (err) => this.error = this.resolveError(err)
    });
  }

  loadBeneficios(): void {
    this.loading = true;
    this.error = undefined;
    this.beneficioService.list().subscribe({
      next: (items) => {
        this.beneficios = items;
        this.loading = false;
        if (this.beneficios.length > 0) {
          this.select(this.beneficios[0]);
        }
      },
      error: (err) => {
        this.error = this.resolveError(err);
        this.loading = false;
      }
    });
  }

  select(item: Beneficio): void {
    this.selected = item;
  }

  private resolveError(err: any): string {
    if (!err) {
      return 'Erro desconhecido.';
    }
    if (err.error?.message) {
      return err.error.message;
    }
    if (err.error?.error) {
      return err.error.error;
    }
    if (typeof err.message === 'string') {
      return err.message;
    }
    return JSON.stringify(err);
  }
}
