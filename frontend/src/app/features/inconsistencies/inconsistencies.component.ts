import { DatePipe, NgClass } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, inject } from '@angular/core';
import { finalize } from 'rxjs';
import { getErrorMessage } from '../../core/http-error.util';
import { Inconsistency, InconsistencyStatus } from '../../core/stock.models';
import { StockService } from '../../core/stock.service';

@Component({
  selector: 'app-inconsistencies',
  imports: [DatePipe, NgClass],
  templateUrl: './inconsistencies.component.html',
  styleUrl: './inconsistencies.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class InconsistenciesComponent {
  protected isLoading = false;
  protected errorMessage = '';
  protected inconsistencies: Inconsistency[] = [];
  protected hasLoaded = false;

  private readonly stockService = inject(StockService);
  private readonly cdr = inject(ChangeDetectorRef);

  protected refresh(): void {
    this.errorMessage = '';
    this.isLoading = true;

    this.stockService
      .getInconsistencies()
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.hasLoaded = true;
          this.cdr.markForCheck();
        })
      )
      .subscribe({
        next: (response) => {
          this.inconsistencies = response;
          this.cdr.markForCheck();
        },
        error: (error: unknown) => {
          this.inconsistencies = [];
          this.errorMessage = getErrorMessage(error);
          this.cdr.markForCheck();
        }
      });
  }

  protected statusClass(status: InconsistencyStatus): string {
    return status === 'PENDING' ? 'status-pending' : 'status-problem';
  }
}
