export type StockEventType =
  | 'ORDER_CREATED'
  | 'ORDER_CANCELLED'
  | 'STOCK_ADJUSTED'
  | 'STOCK_SYNC_SENT'
  | 'MARKETPLACE_STOCK_RESTORED';

export type EventProcessingStatus = 'PROCESSED' | 'IGNORED' | 'PENDING' | 'INCONSISTENT';

export type InconsistencyStatus = 'PENDING' | 'RESOLVED';

export interface EventRequest {
  eventId: string;
  type: StockEventType;
  accountId: string;
  sku: string;
  occurredAt: string;
  quantity?: number;
  available?: number;
  quantitySent?: number;
  externalOrderId?: string;
  marketplace?: string;
}

export interface EventResponse {
  status: EventProcessingStatus;
  message: string;
}

export interface StockBalance {
  accountId: string;
  sku: string;
  available: number;
  updatedAt: string;
}

export interface StockMovement {
  id: number;
  eventId: string;
  type: StockEventType;
  quantityChange: number;
  balanceAfter: number;
  externalOrderId: string | null;
  marketplace: string | null;
  occurredAt: string;
  createdAt: string;
}

export interface Inconsistency {
  id: number;
  eventId: string;
  reason: string;
  status: InconsistencyStatus;
  payload: string;
  createdAt: string;
}

export const STOCK_EVENT_TYPES: readonly StockEventType[] = [
  'STOCK_ADJUSTED',
  'ORDER_CREATED',
  'ORDER_CANCELLED',
  'STOCK_SYNC_SENT',
  'MARKETPLACE_STOCK_RESTORED'
] as const;

export const EVENT_TYPE_LABELS: Record<StockEventType, string> = {
  STOCK_ADJUSTED: 'STOCK_ADJUSTED',
  ORDER_CREATED: 'ORDER_CREATED',
  ORDER_CANCELLED: 'ORDER_CANCELLED',
  STOCK_SYNC_SENT: 'STOCK_SYNC_SENT',
  MARKETPLACE_STOCK_RESTORED: 'MARKETPLACE_STOCK_RESTORED'
};
