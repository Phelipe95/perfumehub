/** Item de compra ainda em edição no formulário. */
export interface PurchaseItemDraft {
  key: string;
  productId: number;
  productName: string;
  /** Custo unitário normalizado, ex.: "89.90". */
  unitCost: string;
  quantity: number;
}

export interface PurchaseRequest {
  dataCompra: string;
  itens: {
    produtoId: number;
    quantidade: number;
    custoUnitario: string;
  }[];
}

export interface StockEntryResponse {
  id: number;
  produtoId: number;
  dataCompra: string;
  quantidade: number;
  custoUnitario: number;
}
