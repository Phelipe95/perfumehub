import { useCallback, useEffect, useRef, useState } from 'react';
import type { Category } from '../models/category';
import type { Product } from '../models/product';
import { isAbortError } from '../services/api';
import { getCategories } from '../services/categoryService';
import { getProducts } from '../services/productService';

type CatalogStatus = 'loading' | 'ready' | 'error';

const LOAD_ERROR_MESSAGE = 'Não foi possível carregar o catálogo. Verifique a conexão com a API.';

/**
 * Produtos e categorias carregados da API, com operações para manter a lista
 * em memória sincronizada após cadastros, edições e exclusões.
 */
export function useCatalog() {
  const [products, setProducts] = useState<Product[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [status, setStatus] = useState<CatalogStatus>('loading');
  const [error, setError] = useState('');
  const [refreshing, setRefreshing] = useState(false);
  const [reloadToken, setReloadToken] = useState(0);
  const refreshController = useRef<AbortController | null>(null);

  useEffect(() => {
    const controller = new AbortController();

    async function loadCatalog() {
      try {
        const [productsData, categoriesData] = await Promise.all([
          getProducts(controller.signal),
          getCategories(controller.signal),
        ]);

        setProducts(productsData);
        setCategories(categoriesData);
        setStatus('ready');
      } catch (failure) {
        if (isAbortError(failure)) return;

        setError(LOAD_ERROR_MESSAGE);
        setStatus('error');
      }
    }

    loadCatalog();

    return () => controller.abort();
  }, [reloadToken]);

  useEffect(() => () => refreshController.current?.abort(), []);

  /** Recarrega tudo do zero (ex.: botão "Tentar novamente"). */
  const reload = useCallback(() => {
    setStatus('loading');
    setError('');
    setReloadToken((token) => token + 1);
  }, []);

  /**
   * Atualiza os produtos em segundo plano, mantendo a lista atual visível.
   * Lança erro se a atualização falhar.
   */
  const refreshProducts = useCallback(async () => {
    refreshController.current?.abort();
    const controller = new AbortController();
    refreshController.current = controller;

    setRefreshing(true);

    try {
      setProducts(await getProducts(controller.signal));
    } catch (failure) {
      if (!isAbortError(failure)) throw failure;
    } finally {
      if (refreshController.current === controller) {
        setRefreshing(false);
      }
    }
  }, []);

  const upsertProduct = useCallback((product: Product) => {
    setProducts((current) =>
      current.some((item) => item.id === product.id)
        ? current.map((item) => (item.id === product.id ? product : item))
        : [...current, product],
    );
  }, []);

  const removeProduct = useCallback((productId: number) => {
    setProducts((current) => current.filter((product) => product.id !== productId));
  }, []);

  const upsertCategory = useCallback((category: Category) => {
    setCategories((current) =>
      current.some((item) => item.id === category.id)
        ? current.map((item) => (item.id === category.id ? category : item))
        : [...current, category],
    );

    // Mantém o nome exibido nos produtos coerente após renomear a categoria.
    setProducts((current) =>
      current.map((product) =>
        product.categoryId === category.id && product.categoryName !== category.name
          ? { ...product, categoryName: category.name }
          : product,
      ),
    );
  }, []);

  const removeCategory = useCallback((categoryId: number) => {
    setCategories((current) => current.filter((category) => category.id !== categoryId));
  }, []);

  return {
    products,
    categories,
    loading: status === 'loading',
    error: status === 'error' ? error : '',
    refreshing,
    reload,
    refreshProducts,
    upsertProduct,
    removeProduct,
    upsertCategory,
    removeCategory,
  };
}
