import { useState } from 'react';
import { CatalogFilters } from '../../components/CatalogFilters';
import { DefaultButton } from '../../components/DefaultButton';
import { DeleteProductDialog } from '../../components/DeleteProductDialog';
import { ProductCard } from '../../components/ProductCard';
import { ProductCardSkeleton } from '../../components/ProductCardSkeleton';
import { ProductDialog } from '../../components/ProductDialog';
import { PurchaseDialog } from '../../components/PurchaseDialog';
import { useToast } from '../../contexts/ToastContext';
import { useCatalog } from '../../hooks/useCatalog';
import { useDocumentTitle } from '../../hooks/useDocumentTitle';
import type { Product } from '../../models/product';
import type { StockEntryResponse } from '../../models/purchase';
import { getErrorMessage } from '../../services/api';
import { setProductActive } from '../../services/productService';
import { DEFAULT_FILTERS, filterProducts, sortProducts } from '../../utils/catalog';
import styles from './styles.module.css';

/** `undefined` = fechado; `null` = cadastro; produto = edição. */
type ProductDialogState = Product | null | undefined;

export function Inventory() {
  useDocumentTitle('Meu estoque');

  const catalog = useCatalog();
  const { products, categories, loading, error, refreshing } = catalog;
  const { showToast } = useToast();

  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const [productDialog, setProductDialog] = useState<ProductDialogState>(undefined);
  const [purchaseDialogOpen, setPurchaseDialogOpen] = useState(false);
  const [deletingProduct, setDeletingProduct] = useState<Product | null>(null);
  const [busyProductId, setBusyProductId] = useState<number | null>(null);

  const visibleProducts = sortProducts(filterProducts(products, filters), filters.sort);
  const hasActiveProducts = products.some((product) => product.active);

  function handleProductSaved(product: Product, action: 'created' | 'updated') {
    catalog.upsertProduct(product);
    setProductDialog(undefined);
    showToast(action === 'created' ? 'Produto cadastrado.' : 'Produto atualizado.');
  }

  async function handlePurchaseSaved(entries: StockEntryResponse[]) {
    setPurchaseDialogOpen(false);

    const units = entries.reduce((total, entry) => total + entry.quantidade, 0);
    showToast(`Compra registrada: ${units} ${units === 1 ? 'unidade' : 'unidades'}.`);

    try {
      await catalog.refreshProducts();
    } catch {
      showToast('Não foi possível atualizar o estoque exibido. Atualize a página.', 'error');
    }
  }

  function handleProductDeleted(product: Product) {
    catalog.removeProduct(product.id);
    setDeletingProduct(null);
    showToast(`Produto "${product.name}" excluído.`);
  }

  async function handleToggleActive(product: Product) {
    if (busyProductId !== null) return;

    setBusyProductId(product.id);

    try {
      const updated = await setProductActive(product.id, !product.active);
      catalog.upsertProduct(updated);
      showToast(updated.active ? 'Produto reativado.' : 'Produto inativado.');
    } catch (failure) {
      showToast(getErrorMessage(failure, 'Não foi possível alterar o produto.'), 'error');
    } finally {
      setBusyProductId(null);
    }
  }

  function renderCatalog() {
    if (loading) {
      return (
        <div role='status' aria-label='Carregando catálogo' className={styles.productGrid}>
          {Array.from({ length: 4 }, (_, index) => (
            <ProductCardSkeleton key={index} />
          ))}
        </div>
      );
    }

    if (error) {
      return (
        <div className={styles.emptyMessage} role='alert'>
          <p>{error}</p>
          <DefaultButton variant='primary' onClick={catalog.reload}>
            Tentar novamente
          </DefaultButton>
        </div>
      );
    }

    if (products.length === 0) {
      return (
        <div className={styles.emptyMessage} role='status'>
          <p>Nenhum produto cadastrado ainda.</p>
          <DefaultButton variant='primary' onClick={() => setProductDialog(null)}>
            Cadastrar o primeiro produto
          </DefaultButton>
        </div>
      );
    }

    if (visibleProducts.length === 0) {
      return (
        <p className={styles.emptyMessage} role='status'>
          Nenhum produto encontrado para os filtros selecionados.
        </p>
      );
    }

    return (
      <div className={styles.productGrid} aria-busy={refreshing}>
        {visibleProducts.map((product) => (
          <ProductCard
            key={product.id}
            product={product}
            busy={busyProductId === product.id}
            onEdit={() => setProductDialog(product)}
            onDelete={() => setDeletingProduct(product)}
            onToggleActive={() => handleToggleActive(product)}
          />
        ))}
      </div>
    );
  }

  return (
    <section aria-labelledby='inventory-title'>
      <div className={styles.catalogHeader}>
        <div>
          <h1 id='inventory-title'>Meu estoque</h1>
          <p>
            Acompanhe os produtos da sua perfumaria.
            {refreshing && (
              <span className={styles.refreshing} role='status'>
                {' '}
                Atualizando estoque...
              </span>
            )}
          </p>
        </div>

        <div className={styles.catalogActions}>
          <DefaultButton
            variant='primary'
            onClick={() => setProductDialog(null)}
            disabled={loading || Boolean(error)}
          >
            Novo produto
          </DefaultButton>

          <DefaultButton
            onClick={() => setPurchaseDialogOpen(true)}
            disabled={loading || Boolean(error) || !hasActiveProducts}
            title={
              hasActiveProducts ? undefined : 'Cadastre um produto antes de registrar compras.'
            }
          >
            Registrar compra
          </DefaultButton>

          <DefaultButton disabled title='Em breve'>
            Registrar venda
          </DefaultButton>
        </div>
      </div>

      <CatalogFilters categories={categories} filters={filters} onChange={setFilters} />

      {renderCatalog()}

      <ProductDialog
        open={productDialog !== undefined}
        product={productDialog ?? null}
        categories={categories}
        onCategoryCreated={catalog.upsertCategory}
        onSaved={handleProductSaved}
        onClose={() => setProductDialog(undefined)}
      />

      <PurchaseDialog
        open={purchaseDialogOpen}
        products={products}
        onSaved={handlePurchaseSaved}
        onClose={() => setPurchaseDialogOpen(false)}
      />

      <DeleteProductDialog
        product={deletingProduct}
        onDeleted={handleProductDeleted}
        onClose={() => setDeletingProduct(null)}
      />
    </section>
  );
}
