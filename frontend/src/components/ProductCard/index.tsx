import type { Product } from '../../models/product';
import { getStockStatus } from '../../utils/catalog';
import { formatCurrency } from '../../utils/formatCurrency';
import { DefaultButton } from '../DefaultButton';
import styles from './styles.module.css';

interface ProductCardProps {
  product: Product;
  onEdit: () => void;
  onDelete: () => void;
  onToggleActive: () => void;
  /** Bloqueia as ações enquanto uma operação sobre o produto está em andamento. */
  busy?: boolean;
}

const stockLabels = {
  out: 'Sem estoque',
  low: 'Estoque baixo',
  ok: null,
} as const;

export function ProductCard({
  product,
  onEdit,
  onDelete,
  onToggleActive,
  busy = false,
}: ProductCardProps) {
  const stockStatus = getStockStatus(product.quantity);
  const stockLabel = stockLabels[stockStatus];

  return (
    <article
      className={product.active ? styles.productCard : `${styles.productCard} ${styles.inactive}`}
    >
      <div className={styles.productVisual}>
        <span className={styles.productCategory}>{product.categoryName}</span>

        <div className={styles.badges}>
          {!product.active && (
            <span className={`${styles.badge} ${styles.badgeMuted}`}>Inativo</span>
          )}
          {product.active && stockLabel && (
            <span className={`${styles.badge} ${styles[`badge-${stockStatus}`]}`}>
              {stockLabel}
            </span>
          )}
        </div>
      </div>

      <div className={styles.productDetails}>
        <h2>{product.name}</h2>

        <div className={styles.productSummary}>
          <span className={styles.productPrice}>{formatCurrency(product.price)}</span>
          <span>{product.quantity} un.</span>
        </div>

        <dl className={styles.costs}>
          <div>
            <dt>Custo médio</dt>
            <dd>{product.averageCost === null ? '—' : formatCurrency(product.averageCost)}</dd>
          </div>
          <div>
            <dt>Margem</dt>
            <dd
              className={
                product.margin !== null && product.margin < 0 ? styles.negative : undefined
              }
            >
              {product.margin === null ? '—' : formatCurrency(product.margin)}
            </dd>
          </div>
        </dl>

        <div className={styles.productActions}>
          <DefaultButton variant='secondary' onClick={onEdit} disabled={busy}>
            Editar
          </DefaultButton>

          {product.hasPurchases ? (
            <DefaultButton
              variant={product.active ? 'danger' : 'secondary'}
              onClick={onToggleActive}
              disabled={busy}
              title={
                product.active
                  ? 'Produtos com compras registradas não podem ser excluídos, apenas inativados.'
                  : undefined
              }
            >
              {product.active ? 'Inativar' : 'Reativar'}
            </DefaultButton>
          ) : (
            <DefaultButton variant='danger' onClick={onDelete} disabled={busy}>
              Excluir
            </DefaultButton>
          )}
        </div>
      </div>
    </article>
  );
}
