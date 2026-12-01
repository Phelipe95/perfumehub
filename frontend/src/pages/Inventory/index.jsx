import { useEffect, useRef, useState } from 'react';
import { MainTemplate } from '../../templates/MainTemplate';
import { CatalogFilters } from '../../components/CatalogFilters';
import { DefaultButton } from '../../components/DefaultButton';
import { ProductCard } from '../../components/ProductCard';
import { ProductCardSkeleton } from "../../components/ProductCardSkeleton/index.jsx";
import { ProductDialog } from '../../components/ProductDialog';
import { PurchaseDialog } from '../../components/PurchaseDialog';
import { DeleteProductDialog } from '../../components/DeleteProductDialog';
import { useCatalog } from '../../hooks/useCatalog';
import styles from './styles.module.css';

export function Inventory() {
  const {
    products,
    categories,
    loading,
    error,
    addCategory,
    addProduct,
    refreshProducts,
    replaceProduct,
    removeProduct,
  } = useCatalog();
  const [search, setSearch] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');
  const productDialog = useRef(null);
  const purchaseDialog = useRef(null);
  const [refreshingProducts, setRefreshingProducts] = useState(false);
  const [catalogWarning, setCatalogWarning] = useState('');
  const [editingProduct, setEditingProduct] = useState(null);
  const deleteProductDialog = useRef(null);
  const [deletingProduct, setDeletingProduct] = useState(null);

  const filteredProducts = products.filter(product => {
    const matchesSearch = product.name.toLocaleLowerCase('pt-BR')
      .includes(search.trim().toLocaleLowerCase('pt-BR'));
    const matchesCategory = selectedCategory === '' ||
      product.category === selectedCategory;
    return matchesSearch && matchesCategory;
  });

  useEffect(() => {
    document.title = 'PerfumeHub | Meu estoque';
  }, []);

  useEffect(() => {
    if (editingProduct !== null) {
      productDialog.current.showModal();
    }
  }, [editingProduct]);

  useEffect(() => {
    if (deletingProduct !== null) {
      deleteProductDialog.current.showModal();
    }
  }, [deletingProduct]);

  async function handlePurchaseCreated() {
    setCatalogWarning('');
    setRefreshingProducts(true);

    try {
      await refreshProducts();
    } catch {
      setCatalogWarning(
          'Compra registrada. Não foi possível atualizar o estoque exibido. Atualize a página.'
      );
    } finally {
      setRefreshingProducts(false);
    }
  }

  return (
    <MainTemplate>
      <section aria-labelledby='inventory-title'>
        <ProductDialog
            dialogRef={productDialog}
            categories={categories}
            onCategoryCreated={addCategory}
            onProductCreated={addProduct}
            product={editingProduct}
            onProductUpdated={replaceProduct}
            onClose={() => setEditingProduct(null)}
        />
        <PurchaseDialog
            dialogRef={purchaseDialog}
            products={products}
            onPurchaseCreated={handlePurchaseCreated}
        />
        <div className={styles.catalogHeader}>
          <div>
            <h1 id='inventory-title'>Meu estoque</h1>
            <p>Acompanhe os produtos da sua perfumaria.</p>
          </div>
          <div className={styles.catalogActions}>
            <DefaultButton
                variant='primary'
                onClick={() => {
                  setEditingProduct(null);
                  productDialog.current.showModal();
                }}
                disabled={loading || refreshingProducts}
            >
              Novo produto
            </DefaultButton>
            <DefaultButton
                onClick={() => purchaseDialog.current.showModal()}
                disabled={loading || refreshingProducts}
            >
              Registrar compra
            </DefaultButton>
            <DefaultButton>Registrar venda</DefaultButton>
          </div>
        </div>

        <CatalogFilters
          categories={categories}
          search={search}
          setSearch={setSearch}
          selectedCategory={selectedCategory}
          setSelectedCategory={setSelectedCategory}
        />

        {catalogWarning && (
            <p role='alert'>{catalogWarning}</p>
        )}

        {loading || refreshingProducts ? (
          <div role='status' aria-label='Carregando catálogo'>
            <div className={styles.productGrid}>
              {Array.from({ length: 4 }, (_, index) => (
                  <ProductCardSkeleton key={index} />
              ))}
            </div>
          </div>
        ) : error ? (
          <p className={styles.emptyMessage} role='alert'>{error}</p>
        ) : filteredProducts.length === 0 ? (
          <p className={styles.emptyMessage} role='status'>
            Nenhum produto encontrado para os filtros selecionados.
          </p>
        ) : (
          <div className={styles.productGrid}>
            {filteredProducts.map(product => (
              <ProductCard
                key={product.id}
                category={product.category}
                name={product.name}
                price={product.price}
                quantity={product.quantity}
                onEdit={() => setEditingProduct(product)}
                onDelete={() => setDeletingProduct(product)}
              />
            ))}
          </div>
        )}

        <DeleteProductDialog
            dialogRef={deleteProductDialog}
            product={deletingProduct}
            onProductDeleted={removeProduct}
            onClose={() => setDeletingProduct(null)}
        />
      </section>
    </MainTemplate>
  );
}
