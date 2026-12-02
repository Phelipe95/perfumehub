import type { PurchaseItemDraft } from '../../models/purchase';
import { formatCurrency } from '../../utils/formatCurrency';
import { centsToNumber, moneyToCents } from '../../utils/money';
import { getItemSubtotalCents } from '../../utils/purchaseItem';
import styles from './styles.module.css';

interface PurchaseItemCardProps {
  item: PurchaseItemDraft;
  onEdit: (item: PurchaseItemDraft) => void;
  onRemove: (key: string) => void;
  disabled?: boolean;
}

export function PurchaseItemCard({
  item,
  onEdit,
  onRemove,
  disabled = false,
}: PurchaseItemCardProps) {
  return (
    <article className={styles.card}>
      <h3>{item.productName}</h3>

      <div className={styles.details}>
        <span>{item.quantity} un.</span>
        <span>{formatCurrency(centsToNumber(moneyToCents(item.unitCost)))} por unidade</span>
        <strong>Subtotal: {formatCurrency(centsToNumber(getItemSubtotalCents(item)))}</strong>
      </div>

      <div className={styles.actions}>
        <button
          type='button'
          className={styles.editButton}
          disabled={disabled}
          aria-label={`Editar ${item.productName}`}
          onClick={() => onEdit(item)}
        >
          Editar
        </button>
        <button
          type='button'
          className={styles.removeButton}
          disabled={disabled}
          aria-label={`Remover ${item.productName} da compra`}
          onClick={() => onRemove(item.key)}
        >
          Remover
        </button>
      </div>
    </article>
  );
}
