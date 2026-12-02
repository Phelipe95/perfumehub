import { makeProduct } from '../test/factories';
import {
  DEFAULT_FILTERS,
  LOW_STOCK_THRESHOLD,
  filterProducts,
  getStockStatus,
  sortProducts,
} from './catalog';

describe('getStockStatus', () => {
  it('classifica o estoque', () => {
    expect(getStockStatus(0)).toBe('out');
    expect(getStockStatus(1)).toBe('low');
    expect(getStockStatus(LOW_STOCK_THRESHOLD)).toBe('low');
    expect(getStockStatus(LOW_STOCK_THRESHOLD + 1)).toBe('ok');
  });
});

describe('filterProducts', () => {
  const ambar = makeProduct({ id: 1, name: 'Âmbar Noir', categoryId: 1 });
  const floral = makeProduct({ id: 2, name: 'Floral Rosé', categoryId: 2 });
  const inativo = makeProduct({ id: 3, name: 'Ambar Antigo', categoryId: 1, active: false });
  const products = [ambar, floral, inativo];

  it('mostra apenas ativos por padrão', () => {
    expect(filterProducts(products, DEFAULT_FILTERS)).toEqual([ambar, floral]);
  });

  it('busca sem acento e filtra por categoria', () => {
    const result = filterProducts(products, {
      ...DEFAULT_FILTERS,
      search: 'ambar',
      categoryId: '1',
      status: 'all',
    });

    expect(result).toEqual([ambar, inativo]);
  });

  it('mostra apenas inativos', () => {
    expect(filterProducts(products, { ...DEFAULT_FILTERS, status: 'inactive' })).toEqual([inativo]);
  });
});

describe('sortProducts', () => {
  const a = makeProduct({ id: 1, name: 'Ébano', price: 200, quantity: 1 });
  const b = makeProduct({ id: 2, name: 'Cedro', price: 100, quantity: 5 });
  const c = makeProduct({ id: 3, name: 'âmbar', price: 100, quantity: 5 });

  const names = (sort: Parameters<typeof sortProducts>[1]) =>
    sortProducts([a, b, c], sort).map((product) => product.name);

  it('ordena por nome ignorando acentos e caixa', () => {
    expect(names('name-asc')).toEqual(['âmbar', 'Cedro', 'Ébano']);
  });

  it('ordena por preço e desempata pelo nome', () => {
    expect(names('price-asc')).toEqual(['âmbar', 'Cedro', 'Ébano']);
    expect(names('price-desc')).toEqual(['Ébano', 'âmbar', 'Cedro']);
  });

  it('ordena por estoque', () => {
    expect(names('stock-asc')).toEqual(['Ébano', 'âmbar', 'Cedro']);
    expect(names('stock-desc')).toEqual(['âmbar', 'Cedro', 'Ébano']);
  });

  it('não altera a lista original', () => {
    const original = [a, b, c];
    sortProducts(original, 'name-asc');
    expect(original).toEqual([a, b, c]);
  });
});
