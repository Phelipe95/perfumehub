import type { Product } from '../models/product';
import { includesNormalized } from './normalizeText';

/** A partir desta quantidade (inclusive), o estoque é considerado baixo. */
export const LOW_STOCK_THRESHOLD = 3;

export type StockStatus = 'out' | 'low' | 'ok';

export type StatusFilter = 'active' | 'inactive' | 'all';

export type ProductSort = 'name-asc' | 'price-asc' | 'price-desc' | 'stock-asc' | 'stock-desc';

export interface CatalogFilterState {
  search: string;
  /** ID da categoria como texto ('' = todas). */
  categoryId: string;
  status: StatusFilter;
  sort: ProductSort;
}

export const DEFAULT_FILTERS: CatalogFilterState = {
  search: '',
  categoryId: '',
  status: 'active',
  sort: 'name-asc',
};

export function getStockStatus(quantity: number): StockStatus {
  if (quantity <= 0) return 'out';
  if (quantity <= LOW_STOCK_THRESHOLD) return 'low';
  return 'ok';
}

export function filterProducts(products: Product[], filters: CatalogFilterState): Product[] {
  return products.filter((product) => {
    const matchesSearch = includesNormalized(product.name, filters.search);
    const matchesCategory =
      filters.categoryId === '' || product.categoryId === Number(filters.categoryId);
    const matchesStatus =
      filters.status === 'all' || product.active === (filters.status === 'active');

    return matchesSearch && matchesCategory && matchesStatus;
  });
}

const collator = new Intl.Collator('pt-BR', { sensitivity: 'base' });

const comparators: Record<ProductSort, (a: Product, b: Product) => number> = {
  'name-asc': (a, b) => collator.compare(a.name, b.name),
  'price-asc': (a, b) => a.price - b.price,
  'price-desc': (a, b) => b.price - a.price,
  'stock-asc': (a, b) => a.quantity - b.quantity,
  'stock-desc': (a, b) => b.quantity - a.quantity,
};

export function sortProducts(products: Product[], sort: ProductSort): Product[] {
  const compare = comparators[sort];

  // Desempate pelo nome para manter a ordem estável e previsível.
  return [...products].sort(
    (a, b) => compare(a, b) || comparators['name-asc'](a, b) || a.id - b.id,
  );
}
