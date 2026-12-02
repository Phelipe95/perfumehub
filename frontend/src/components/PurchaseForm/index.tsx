import { useState, type FormEvent } from 'react';
import type { Product } from '../../models/product';
import type { PurchaseItemDraft, StockEntryResponse } from '../../models/purchase';
import { getErrorMessage } from '../../services/api';
import { createPurchase } from '../../services/purchaseService';
import { getTodayDate, isFutureDate } from '../../utils/date';
import { formatCurrency } from '../../utils/formatCurrency';
import { centsToNumber, moneyToInput } from '../../utils/money';
import {
  getPurchaseTotalCents,
  upsertPurchaseItem,
  validatePurchaseItem,
  type QuantityValue,
} from '../../utils/purchaseItem';
import { DefaultButton } from '../DefaultButton';
import { ProductSearch } from '../ProductSearch';
import { PurchaseItemCard } from '../PurchaseItemCard';
import { PurchaseItemFields } from '../PurchaseItemFields';
import styles from './styles.module.css';

interface PurchaseFormProps {
  products: Product[];
  onSaved: (entries: StockEntryResponse[]) => void;
  onBusyChange: (busy: boolean) => void;
}

type ItemResult = { items: PurchaseItemDraft[] } | { error: string };

export function PurchaseForm({ products, onSaved, onBusyChange }: PurchaseFormProps) {
  const [purchaseDate, setPurchaseDate] = useState(getTodayDate);
  const [items, setItems] = useState<PurchaseItemDraft[]>([]);
  const [showItemForm, setShowItemForm] = useState(true);
  const [editingKey, setEditingKey] = useState<string | null>(null);
  const [productSearch, setProductSearch] = useState('');
  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);
  const [unitCost, setUnitCost] = useState('');
  const [quantity, setQuantity] = useState<QuantityValue>(1);
  const [itemError, setItemError] = useState('');
  const [purchaseError, setPurchaseError] = useState('');
  const [saving, setSaving] = useState(false);

  const totalCents = getPurchaseTotalCents(items);
  const itemFormFilled = selectedProduct !== null || productSearch.trim() !== '' || unitCost !== '';

  function resetItemForm() {
    setProductSearch('');
    setSelectedProduct(null);
    setUnitCost('');
    setQuantity(1);
    setItemError('');
    setEditingKey(null);
  }

  /** Valida o item em edição e devolve a nova lista (sem alterar o estado). */
  function buildItems(): ItemResult {
    if (!selectedProduct) {
      return { error: 'Selecione um produto da lista de sugestões.' };
    }

    const validation = validatePurchaseItem(unitCost, quantity);

    if (validation.error || !validation.unitCost) {
      return { error: validation.error ?? 'Dados do item inválidos.' };
    }

    const result = upsertPurchaseItem(
      items,
      {
        key: editingKey ?? crypto.randomUUID(),
        productId: selectedProduct.id,
        productName: selectedProduct.name,
        unitCost: validation.unitCost,
        quantity: Number(quantity),
      },
      editingKey,
    );

    return result.error ? { error: result.error } : { items: result.items };
  }

  function handleSaveItem() {
    const result = buildItems();

    if ('error' in result) {
      setItemError(result.error);
      return;
    }

    setItems(result.items);
    resetItemForm();
    setShowItemForm(false);
  }

  function handleCancelItem() {
    resetItemForm();
    setShowItemForm(false);
  }

  function handleEditItem(item: PurchaseItemDraft) {
    const product = products.find((current) => current.id === item.productId) ?? null;

    setEditingKey(item.key);
    setSelectedProduct(product);
    setProductSearch(item.productName);
    setUnitCost(moneyToInput(Number(item.unitCost)));
    setQuantity(item.quantity);
    setItemError('');
    setShowItemForm(true);
  }

  function handleRemoveItem(key: string) {
    setItems((current) => current.filter((item) => item.key !== key));

    if (key === editingKey) {
      resetItemForm();
    }
  }

  function updateSaving(value: boolean) {
    setSaving(value);
    onBusyChange(value);
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (saving) return;

    setPurchaseError('');

    if (isFutureDate(purchaseDate)) {
      setPurchaseError('A data da compra não pode estar no futuro.');
      return;
    }

    let finalItems = items;

    // Um item preenchido e ainda não salvo é incluído automaticamente.
    if (showItemForm && itemFormFilled) {
      const result = buildItems();

      if ('error' in result) {
        setItemError(result.error);
        return;
      }

      finalItems = result.items;
      setItems(finalItems);
      resetItemForm();
      setShowItemForm(false);
    }

    if (finalItems.length === 0) {
      setPurchaseError('Adicione ao menos um produto à compra.');
      return;
    }

    updateSaving(true);

    try {
      const entries = await createPurchase({
        dataCompra: purchaseDate,
        itens: finalItems.map((item) => ({
          produtoId: item.productId,
          quantidade: item.quantity,
          custoUnitario: item.unitCost,
        })),
      });

      updateSaving(false);
      onSaved(entries);
    } catch (failure) {
      setPurchaseError(getErrorMessage(failure, 'Não foi possível registrar a compra.'));
      updateSaving(false);
    }
  }

  return (
    <form className={styles.purchaseForm} onSubmit={handleSubmit} noValidate>
      <fieldset className={styles.purchaseFields} disabled={saving}>
        <label>
          <span>Data da compra</span>
          <input
            name='dataCompra'
            type='date'
            required
            max={getTodayDate()}
            value={purchaseDate}
            onChange={(event) => setPurchaseDate(event.target.value)}
          />
        </label>

        {items.length > 0 && (
          <section className={styles.purchaseItems} aria-label='Produtos adicionados à compra'>
            {items.map((item) => (
              <PurchaseItemCard
                key={item.key}
                item={item}
                disabled={item.key === editingKey}
                onEdit={handleEditItem}
                onRemove={handleRemoveItem}
              />
            ))}
          </section>
        )}

        {showItemForm ? (
          <div className={styles.itemForm}>
            <ProductSearch
              id='purchase-product-search'
              products={products}
              search={productSearch}
              selectedProduct={selectedProduct}
              onSearchChange={(text) => {
                setProductSearch(text);
                setSelectedProduct(null);
              }}
              onSelect={(product) => {
                setSelectedProduct(product);
                setProductSearch(product.name);
              }}
            />

            <PurchaseItemFields
              idPrefix='purchase-item'
              unitCost={unitCost}
              onUnitCostChange={setUnitCost}
              quantity={quantity}
              onQuantityChange={setQuantity}
            />

            {itemError && <p role='alert'>{itemError}</p>}

            <div className={styles.itemActions}>
              {/* Sem itens na compra, não há para onde "voltar": o botão só aparece depois do primeiro item. */}
              {items.length > 0 && (
                <DefaultButton variant='secondary' onClick={handleCancelItem}>
                  Cancelar
                </DefaultButton>
              )}

              <DefaultButton variant='primary' onClick={handleSaveItem}>
                {editingKey ? 'Atualizar item' : 'Salvar item'}
              </DefaultButton>
            </div>
          </div>
        ) : (
          <DefaultButton
            variant='secondary'
            onClick={() => {
              resetItemForm();
              setShowItemForm(true);
            }}
          >
            Adicionar produto
          </DefaultButton>
        )}
      </fieldset>

      <p className={styles.total} aria-live='polite'>
        Total da compra: <strong>{formatCurrency(centsToNumber(totalCents))}</strong>
      </p>

      {purchaseError && <p role='alert'>{purchaseError}</p>}

      <DefaultButton type='submit' variant='primary' disabled={saving}>
        {saving ? 'Registrando...' : 'Registrar compra'}
      </DefaultButton>
    </form>
  );
}
