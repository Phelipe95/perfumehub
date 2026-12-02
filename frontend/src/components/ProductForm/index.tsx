import { useState, type FormEvent } from 'react';
import type { Category } from '../../models/category';
import type { Product } from '../../models/product';
import { getErrorMessage } from '../../services/api';
import { createProduct, updateProduct } from '../../services/productService';
import { getTodayDate, isFutureDate } from '../../utils/date';
import { moneyToInput, parseMoneyInput } from '../../utils/money';
import { validatePurchaseItem, type QuantityValue } from '../../utils/purchaseItem';
import { CategoryRegistration } from '../CategoryRegistration';
import { DefaultButton } from '../DefaultButton';
import { PurchaseItemFields } from '../PurchaseItemFields';
import styles from './styles.module.css';

interface ProductFormProps {
  /** Produto em edição; `null` para cadastro. */
  product: Product | null;
  categories: Category[];
  onCategoryCreated: (category: Category) => void;
  onSaved: (product: Product) => void;
  onBusyChange: (busy: boolean) => void;
}

export function ProductForm({
  product,
  categories,
  onCategoryCreated,
  onSaved,
  onBusyChange,
}: ProductFormProps) {
  const isEditing = product !== null;

  const [name, setName] = useState(product?.name ?? '');
  const [price, setPrice] = useState(product ? moneyToInput(product.price) : '');
  const [categoryId, setCategoryId] = useState(product ? String(product.categoryId) : '');
  const [registerInitialPurchase, setRegisterInitialPurchase] = useState(false);
  const [purchaseDate, setPurchaseDate] = useState(getTodayDate);
  const [unitCost, setUnitCost] = useState('');
  const [quantity, setQuantity] = useState<QuantityValue>(1);
  const [savingProduct, setSavingProduct] = useState(false);
  const [savingCategory, setSavingCategory] = useState(false);
  const [error, setError] = useState('');

  const busy = savingProduct || savingCategory;

  function updateSaving(setter: (value: boolean) => void, value: boolean, other: boolean) {
    setter(value);
    onBusyChange(value || other);
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy) return;

    const normalizedPrice = parseMoneyInput(price);

    if (normalizedPrice === null) {
      setError('Informe um preço válido de até 99.999.999,99, com até duas casas decimais.');
      return;
    }

    let initialPurchase = null;

    if (!isEditing && registerInitialPurchase) {
      if (isFutureDate(purchaseDate)) {
        setError('A data da compra não pode estar no futuro.');
        return;
      }

      const validation = validatePurchaseItem(unitCost, quantity);

      if (validation.error || !validation.unitCost) {
        setError(validation.error ?? 'Dados da compra inválidos.');
        return;
      }

      initialPurchase = {
        dataCompra: purchaseDate,
        quantidade: Number(quantity),
        custoUnitario: validation.unitCost,
      };
    }

    updateSaving(setSavingProduct, true, savingCategory);
    setError('');

    try {
      const saved = isEditing
        ? await updateProduct(product.id, {
            nome: name.trim(),
            preco: normalizedPrice,
            categoriaId: Number(categoryId),
            versao: product.version,
          })
        : await createProduct({
            nome: name.trim(),
            preco: normalizedPrice,
            categoriaId: Number(categoryId),
            compraInicial: initialPurchase,
          });

      updateSaving(setSavingProduct, false, savingCategory);
      onSaved(saved);
    } catch (failure) {
      setError(getErrorMessage(failure, 'Não foi possível salvar o produto.'));
      updateSaving(setSavingProduct, false, savingCategory);
    }
  }

  return (
    <form className={styles.productForm} onSubmit={handleSubmit}>
      <label>
        <span>Nome do produto</span>
        <input
          name='nome'
          type='text'
          maxLength={150}
          required
          disabled={busy}
          value={name}
          onChange={(event) => setName(event.target.value)}
        />
      </label>

      <label>
        <span>Preço de venda (R$)</span>
        <input
          name='preco'
          type='text'
          inputMode='decimal'
          autoComplete='off'
          placeholder='0,00'
          required
          disabled={busy}
          value={price}
          onChange={(event) => setPrice(event.target.value)}
        />
      </label>

      <CategoryRegistration
        categories={categories}
        value={categoryId}
        onChange={setCategoryId}
        onCategoryCreated={onCategoryCreated}
        saving={savingCategory}
        onSavingChange={(value) => updateSaving(setSavingCategory, value, savingProduct)}
        disabled={savingProduct}
      />

      {!isEditing && (
        <label className={styles.purchaseOption}>
          <input
            type='checkbox'
            checked={registerInitialPurchase}
            disabled={busy}
            onChange={(event) => setRegisterInitialPurchase(event.target.checked)}
          />
          <span>Registrar compra inicial</span>
        </label>
      )}

      {!isEditing && registerInitialPurchase && (
        <fieldset className={styles.initialPurchase} disabled={busy}>
          <legend>Compra inicial</legend>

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

          <PurchaseItemFields
            idPrefix='initial-purchase'
            unitCost={unitCost}
            onUnitCostChange={setUnitCost}
            quantity={quantity}
            onQuantityChange={setQuantity}
          />
        </fieldset>
      )}

      {isEditing && (
        <p className={styles.hint}>
          Estoque e custo médio são alterados apenas por compras registradas.
        </p>
      )}

      {error && <p role='alert'>{error}</p>}

      <DefaultButton type='submit' variant='primary' disabled={busy}>
        {savingProduct ? 'Salvando...' : isEditing ? 'Salvar alterações' : 'Cadastrar produto'}
      </DefaultButton>
    </form>
  );
}
