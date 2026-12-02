import type { PurchaseRequest, StockEntryResponse } from '../models/purchase';
import { request } from './api';

export function createPurchase(data: PurchaseRequest): Promise<StockEntryResponse[]> {
  return request<StockEntryResponse[]>('/entradas-estoque/lote', {
    method: 'POST',
    body: data,
    fallbackMessage: 'Não foi possível registrar a compra.',
  });
}
