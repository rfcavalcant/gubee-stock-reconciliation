import { DatePipe, NgClass } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { getErrorMessage } from '../../core/http-error.util';
import { StockMovement } from '../../core/stock.models';
import { StockService } from '../../core/stock.service';

@Component({
  selector: 'app-history',
  imports: [DatePipe, NgClass, ReactiveFormsModule],
  templateUrl: './history.component.html',
  styleUrl: './history.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HistoryComponent {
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
  protected movements: StockMovement[] = [];
  protected hasSearched = false;

  private readonly stockService = inject(StockService);
  private readonly cdr = inject(ChangeDetectorRef);

  protected lookup(): void {
    this.errorMessage = '';
    this.movements = [];
    this.hasSearched = true;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { accountId, sku } = this.form.getRawValue();
    this.isLoading = true;

    this.stockService
      .getHistory(accountId.trim(), sku.trim())
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.markForCheck();
        })
      )
      .subscribe({
        next: (response) => {
          this.movements = response;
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

  protected variationClass(change: number): string {
    if (change > 0) {
      return 'variation-positive';
    }

    if (change < 0) {
      return 'variation-negative';
    }

    return 'variation-neutral';
  }

  protected formatChange(change: number): string {
    return change > 0 ? `+${change}` : `${change}`;
  }
}
