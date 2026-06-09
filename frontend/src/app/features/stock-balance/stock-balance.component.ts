import { DatePipe, NgClass } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { getErrorMessage } from '../../core/http-error.util';
import { StockBalance } from '../../core/stock.models';
import { StockService } from '../../core/stock.service';

@Component({
  selector: 'app-stock-balance',
  imports: [DatePipe, NgClass, ReactiveFormsModule],
  templateUrl: './stock-balance.component.html',
  styleUrl: './stock-balance.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class StockBalanceComponent {
  protected readonly form = new FormGroup({
    accountId: new FormControl('acc-1', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    sku: new FormControl('SKU-123', {
      nonNullable: true,
      validators: [Validators.required]
    })
  });

  protected isLoading = false;
  protected errorMessage = '';
  protected balance: StockBalance | null = null;

  private readonly stockService = inject(StockService);
  private readonly cdr = inject(ChangeDetectorRef);

  protected lookup(): void {
    this.errorMessage = '';
    this.balance = null;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { accountId, sku } = this.form.getRawValue();
    this.isLoading = true;

    this.stockService
      .getStock(accountId.trim(), sku.trim())
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.markForCheck();
        })
      )
      .subscribe({
        next: (response) => {
          this.balance = response;
          this.cdr.markForCheck();
        },
        error: (error: unknown) => {
          this.errorMessage = getErrorMessage(error);
          this.cdr.markForCheck();
        }
      });
  }

  protected controlHasError(controlName: 'accountId' | 'sku'): boolean {
    const control = this.form.controls[controlName];
    return control.invalid && (control.touched || control.dirty);
  }

  protected balanceTone(): string {
    if (!this.balance) {
      return '';
    }

    return this.balance.available > 0 ? 'balance-positive' : 'balance-neutral';
  }
}
