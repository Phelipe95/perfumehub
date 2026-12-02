import type { QuantityValue } from '../../utils/purchaseItem';
import { QuantityInput } from '../QuantityInput';
import styles from './styles.module.css';

interface PurchaseItemFieldsProps {
  idPrefix: string;
  unitCost: string;
  onUnitCostChange: (value: string) => void;
  quantity: QuantityValue;
  onQuantityChange: (value: QuantityValue) => void;
  disabled?: boolean;
}

/**
 * Campos de custo unitário e quantidade, usados tanto na compra inicial do
 * cadastro de produto quanto no registro de compras.
 */
export function PurchaseItemFields({
  idPrefix,
  unitCost,
  onUnitCostChange,
  quantity,
  onQuantityChange,
  disabled = false,
}: PurchaseItemFieldsProps) {
  return (
    <>
      <div className={styles.field}>
        <label htmlFor={`${idPrefix}-unit-cost`}>Custo de compra por unidade (R$)</label>
        <input
          id={`${idPrefix}-unit-cost`}
          // Texto (e não number) para aceitar vírgula como separador decimal.
          type='text'
          inputMode='decimal'
          autoComplete='off'
          placeholder='0,00'
          required
          disabled={disabled}
          value={unitCost}
          onChange={(event) => onUnitCostChange(event.target.value)}
        />
      </div>

      <div className={styles.field}>
        <label htmlFor={`${idPrefix}-quantity`}>Quantidade comprada</label>
        <QuantityInput
          id={`${idPrefix}-quantity`}
          value={quantity}
          onChange={onQuantityChange}
          disabled={disabled}
        />
      </div>
    </>
  );
}
