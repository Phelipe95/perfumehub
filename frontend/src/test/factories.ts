import type { Product } from '../models/product';

let nextId = 1;

export function makeProduct(overrides: Partial<Product> = {}): Product {
  const id = overrides.id ?? nextId++;

  return {
    id,
    name: `Produto ${id}`,
    price: 100,
    quantity: 10,
    categoryId: 1,
    categoryName: 'Amadeirados',
    averageCost: 50,
    margin: 50,
    active: true,
    hasPurchases: true,
    version: 0,
    ...overrides,
  };
}
