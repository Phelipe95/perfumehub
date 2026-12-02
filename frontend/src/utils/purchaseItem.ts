import type { PurchaseItemDraft } from '../models/purchase';
import { moneyToCents, parseMoneyInput } from './money';

export const MAX_QUANTITY = 2_147_483_647;

export type QuantityValue = number | '';

interface PurchaseItemValidation {
  unitCost?: string;
  error?: string;
}

/** Valida custo e quantidade de um item de compra. */
export function validatePurchaseItem(
  unitCost: string,
  quantity: QuantityValue,
): PurchaseItemValidation {
  const normalizedCost = parseMoneyInput(unitCost);

  if (normalizedCost === null) {
    return { error: 'Informe um custo válido, com até duas casas decimais.' };
  }

  if (quantity === '' || !Number.isInteger(quantity) || quantity < 1 || quantity > MAX_QUANTITY) {
    return { error: 'Informe uma quantidade inteira maior que zero.' };
  }

  return { unitCost: normalizedCost };
}

export function getItemSubtotalCents(item: Pick<PurchaseItemDraft, 'unitCost' | 'quantity'>) {
  return moneyToCents(item.unitCost) * item.quantity;
}

export function getPurchaseTotalCents(items: PurchaseItemDraft[]): number {
  return items.reduce((total, item) => total + getItemSubtotalCents(item), 0);
}

/**
 * Adiciona um item à compra. Se já existir o mesmo produto com o mesmo custo,
 * soma as quantidades em vez de duplicar a linha. Ao editar (`replaceKey`),
 * o item original é substituído.
 */
export function upsertPurchaseItem(
  items: PurchaseItemDraft[],
  item: PurchaseItemDraft,
  replaceKey: string | null = null,
): { items: PurchaseItemDraft[]; error?: string } {
  const others = replaceKey ? items.filter((current) => current.key !== replaceKey) : items;

  const duplicate = others.find(
    (current) => current.productId === item.productId && current.unitCost === item.unitCost,
  );

  if (duplicate) {
    const quantity = duplicate.quantity + item.quantity;

    if (quantity > MAX_QUANTITY) {
      return { items, error: 'A quantidade total do produto excede o limite permitido.' };
    }

    return {
      items: others.map((current) =>
        current.key === duplicate.key ? { ...current, quantity } : current,
      ),
    };
  }

  if (replaceKey) {
    return {
      items: items.map((current) =>
        current.key === replaceKey ? { ...item, key: replaceKey } : current,
      ),
    };
  }

  return { items: [...items, item] };
}
