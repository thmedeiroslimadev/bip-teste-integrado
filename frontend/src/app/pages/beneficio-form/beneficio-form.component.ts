import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { BeneficioService } from '../../services/beneficio.service';
import { CreateBeneficioPayload } from '../../models/beneficio.model';

@Component({
  selector: 'app-beneficio-form',
  templateUrl: './beneficio-form.component.html',
  styleUrls: ['./beneficio-form.component.scss']
})
export class BeneficioFormComponent {
  saving = false;
  success?: string;
  error?: string;

  form = this.fb.group({
    nome: ['', [Validators.required, Validators.minLength(3)]],
    descricao: [''],
    valor: [null, [Validators.required, Validators.min(0)]]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly beneficioService: BeneficioService,
    private readonly router: Router
  ) {}

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: CreateBeneficioPayload = this.form.value as CreateBeneficioPayload;
    this.saving = true;
    this.error = undefined;

    this.beneficioService.create(payload).subscribe({
      next: (beneficio) => {
        this.saving = false;
        this.success = `Benefício ${beneficio.nome} (#${beneficio.id}) criado com sucesso.`;
        this.form.reset();
      },
      error: (err) => {
        this.saving = false;
        this.error = this.resolveError(err);
      }
    });
  }

  voltar(): void {
    this.router.navigate(['/beneficios']);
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
