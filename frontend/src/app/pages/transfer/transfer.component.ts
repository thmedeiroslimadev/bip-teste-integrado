import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { BeneficioService } from '../../services/beneficio.service';
import { TransferPayload } from '../../models/beneficio.model';

@Component({
  selector: 'app-transfer',
  templateUrl: './transfer.component.html',
  styleUrls: ['./transfer.component.scss']
})
export class TransferComponent {
  processing = false;
  success?: any;
  error?: string;

  form = this.fb.group({
    fromId: [null, [Validators.required]],
    toId: [null, [Validators.required]],
    amount: [null, [Validators.required, Validators.min(0.01)]]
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

    const payload: TransferPayload = this.form.value as TransferPayload;
    this.processing = true;
    this.error = undefined;
    this.success = undefined;

    this.beneficioService.transfer(payload).subscribe({
      next: (response) => {
        this.processing = false;
        this.success = response;
        this.form.reset();
      },
      error: (err) => {
        this.processing = false;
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
