import { NgClass } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  DestroyRef,
  inject
} from '@angular/core';
import {
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidatorFn,
  Validators
} from '@angular/forms';
import { finalize } from 'rxjs';
import { getErrorMessage } from '../../core/http-error.util';
import {
  EVENT_TYPE_LABELS,
  EventProcessingStatus,
  EventRequest,
  EventResponse,
  STOCK_EVENT_TYPES,
  StockEventType
} from '../../core/stock.models';
import { StockService } from '../../core/stock.service';

type EventFormModel = FormGroup<{
  eventId: FormControl<string>;
  type: FormControl<StockEventType>;
  accountId: FormControl<string>;
  sku: FormControl<string>;
  occurredAt: FormControl<string>;
  available: FormControl<number | null>;
  quantity: FormControl<number | null>;
  quantitySent: FormControl<number | null>;
  externalOrderId: FormControl<string>;
  marketplace: FormControl<string>;
}>;

@Component({
  selector: 'app-event-form',
  imports: [NgClass, ReactiveFormsModule],
  templateUrl: './event-form.component.html',
  styleUrl: './event-form.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EventFormComponent {
  protected readonly eventTypes = STOCK_EVENT_TYPES;
  protected readonly eventTypeLabels = EVENT_TYPE_LABELS;
  protected readonly exampleByType: Record<StockEventType, string> = {
    STOCK_ADJUSTED: 'Define o saldo absoluto inicial.',
    ORDER_CREATED: 'Consome saldo a partir de um pedido.',
    ORDER_CANCELLED: 'Devolve saldo de um pedido cancelado.',
    STOCK_SYNC_SENT: 'Registra sincronizacao enviada ao marketplace.',
    MARKETPLACE_STOCK_RESTORED: 'Restaura saldo vindo do marketplace.'
  };

  protected readonly form: EventFormModel = new FormGroup({
    eventId: new FormControl(this.generateEventId(), {
      nonNullable: true,
      validators: [Validators.required]
    }),
    type: new FormControl<StockEventType>('STOCK_ADJUSTED', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    accountId: new FormControl('acc-1', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    sku: new FormControl('SKU-123', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    occurredAt: new FormControl(this.nowIso(), {
      nonNullable: true,
      validators: [Validators.required]
    }),
    available: new FormControl<number | null>(10),
    quantity: new FormControl<number | null>(2),
    quantitySent: new FormControl<number | null>(8),
    externalOrderId: new FormControl('order-100', {
      nonNullable: true
    }),
    marketplace: new FormControl('mercado-livre', {
      nonNullable: true
    })
  });

  protected isSubmitting = false;
  protected submitError = '';
  protected response: EventResponse | null = null;

  private readonly stockService = inject(StockService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);

  constructor() {
    this.applyTypeRules(this.selectedType);

    this.form.controls.type.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((type) => {
        this.response = null;
        this.submitError = '';
        this.applyTypeRules(type);
      });
  }

  protected get selectedType(): StockEventType {
    return this.form.controls.type.getRawValue();
  }

  protected showAvailableField(): boolean {
    return this.selectedType === 'STOCK_ADJUSTED';
  }

  protected showQuantityField(): boolean {
    return (
      this.selectedType === 'ORDER_CREATED' ||
      this.selectedType === 'ORDER_CANCELLED' ||
      this.selectedType === 'MARKETPLACE_STOCK_RESTORED'
    );
  }

  protected showQuantitySentField(): boolean {
    return this.selectedType === 'STOCK_SYNC_SENT';
  }

  protected showExternalOrderField(): boolean {
    return (
      this.selectedType === 'ORDER_CREATED' ||
      this.selectedType === 'ORDER_CANCELLED' ||
      this.selectedType === 'MARKETPLACE_STOCK_RESTORED'
    );
  }

  protected showMarketplaceField(): boolean {
    return (
      this.selectedType === 'STOCK_SYNC_SENT' ||
      this.selectedType === 'MARKETPLACE_STOCK_RESTORED'
    );
  }

  protected regenerateEventId(): void {
    this.form.controls.eventId.setValue(this.generateEventId());
  }

  protected submit(): void {
    this.submitError = '';
    this.response = null;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;

    this.stockService
      .sendEvent(this.buildRequest())
      .pipe(
        finalize(() => {
          this.isSubmitting = false;
          this.cdr.markForCheck();
        })
      )
      .subscribe({
        next: (response) => {
          this.response = response;
          this.form.controls.occurredAt.setValue(this.nowIso());
          this.cdr.markForCheck();
        },
        error: (error: unknown) => {
          this.submitError = getErrorMessage(error);
          this.cdr.markForCheck();
        }
      });
  }

  protected statusClass(status: EventProcessingStatus): string {
    return `status-${status.toLowerCase()}`;
  }

  protected controlHasError(controlName: keyof EventFormModel['controls']): boolean {
    const control = this.form.controls[controlName];
    return control.invalid && (control.touched || control.dirty);
  }

  private buildRequest(): EventRequest {
    const raw = this.form.getRawValue();
    const payload: EventRequest = {
      eventId: raw.eventId.trim(),
      type: raw.type,
      accountId: raw.accountId.trim(),
      sku: raw.sku.trim(),
      occurredAt: raw.occurredAt.trim()
    };

    if (this.showAvailableField() && raw.available !== null) {
      payload.available = raw.available;
    }

    if (this.showQuantityField() && raw.quantity !== null) {
      payload.quantity = raw.quantity;
    }

    if (this.showQuantitySentField() && raw.quantitySent !== null) {
      payload.quantitySent = raw.quantitySent;
    }

    if (this.showExternalOrderField()) {
      payload.externalOrderId = raw.externalOrderId.trim();
    }

    if (this.showMarketplaceField() && raw.marketplace.trim().length > 0) {
      payload.marketplace = raw.marketplace.trim();
    }

    return payload;
  }

  private applyTypeRules(type: StockEventType): void {
    this.setValidators(this.form.controls.available, type === 'STOCK_ADJUSTED', 0);
    this.setValidators(
      this.form.controls.quantity,
      type === 'ORDER_CREATED' ||
        type === 'ORDER_CANCELLED' ||
        type === 'MARKETPLACE_STOCK_RESTORED',
      1
    );
    this.setValidators(this.form.controls.quantitySent, type === 'STOCK_SYNC_SENT', 0);
    this.setValidators(
      this.form.controls.externalOrderId,
      type === 'ORDER_CREATED' ||
        type === 'ORDER_CANCELLED' ||
        type === 'MARKETPLACE_STOCK_RESTORED'
    );
  }

  private setValidators(
    control: FormControl<number | null> | FormControl<string>,
    isRequired: boolean,
    minimum?: number
  ): void {
    const validators: ValidatorFn[] = [];

    if (isRequired) {
      validators.push(Validators.required);
    }

    if (typeof minimum === 'number') {
      validators.push(Validators.min(minimum));
    }

    control.setValidators(validators);
    control.updateValueAndValidity({ emitEvent: false });
  }

  private nowIso(): string {
    return new Date().toISOString();
  }

  private generateEventId(): string {
    return crypto.randomUUID();
  }
}
