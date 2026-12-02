import type { PurchaseItemDraft } from '../models/purchase';
import {
  MAX_QUANTITY,
  getPurchaseTotalCents,
  upsertPurchaseItem,
  validatePurchaseItem,
} from './purchaseItem';

function item(overrides: Partial<PurchaseItemDraft> = {}): PurchaseItemDraft {
  return {
    key: 'a',
    productId: 1,
    productName: 'Âmbar',
    unitCost: '10.00',
    quantity: 1,
    ...overrides,
  };
}

describe('validatePurchaseItem', () => {
  it('normaliza o custo de um item válido', () => {
    expect(validatePurchaseItem('10,5', 2)).toEqual({ unitCost: '10.50' });
  });

  it('rejeita custo inválido', () => {
    expect(validatePurchaseItem('10,555', 1).error).toMatch(/custo válido/);
  });

  it.each(['' as const, 0, -1, 1.5, MAX_QUANTITY + 1])('rejeita quantidade %j', (quantity) => {
    expect(validatePurchaseItem('10', quantity).error).toMatch(/quantidade/);
  });
});

describe('getPurchaseTotalCents', () => {
  it('soma os subtotais em centavos', () => {
    const items = [
      item({ key: 'a', unitCost: '0.10', quantity: 3 }),
      item({ key: 'b', unitCost: '0.20', quantity: 1 }),
    ];

    expect(getPurchaseTotalCents(items)).toBe(50);
  });
});

describe('upsertPurchaseItem', () => {
  it('adiciona um novo item', () => {
    const result = upsertPurchaseItem([item()], item({ key: 'b', productId: 2 }));
    expect(result.items).toHaveLength(2);
  });

  it('junta mesmo produto com mesmo custo', () => {
    const result = upsertPurchaseItem([item({ quantity: 2 })], item({ key: 'b', quantity: 3 }));

    expect(result.items).toEqual([item({ quantity: 5 })]);
  });

  it('mantém linhas separadas para custos diferentes', () => {
    const result = upsertPurchaseItem([item()], item({ key: 'b', unitCost: '12.00' }));
    expect(result.items).toHaveLength(2);
  });

  it('substitui o item em edição', () => {
    const result = upsertPurchaseItem(
      [item(), item({ key: 'b', productId: 2 })],
      item({ key: 'temp', quantity: 7 }),
      'a',
    );

    expect(result.items).toEqual([item({ quantity: 7 }), item({ key: 'b', productId: 2 })]);
  });

  it('ao editar para um item igual a outro, junta os dois', () => {
    const result = upsertPurchaseItem(
      [item({ quantity: 2 }), item({ key: 'b', unitCost: '12.00', quantity: 1 })],
      item({ key: 'b', unitCost: '10.00', quantity: 4 }),
      'b',
    );

    expect(result.items).toEqual([item({ quantity: 6 })]);
  });

  it('recusa juntar acima da quantidade máxima', () => {
    const items = [item({ quantity: MAX_QUANTITY })];
    const result = upsertPurchaseItem(items, item({ key: 'b' }));

    expect(result.error).toBeDefined();
    expect(result.items).toBe(items);
  });
});
