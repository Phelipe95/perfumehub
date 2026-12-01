import { DefaultButton } from '../DefaultButton';
import { formatCurrency } from '../../utils/formatCurrency';
import styles from './styles.module.css';

export function ProductCard({
                                category,
                                name,
                                price,
                                quantity,
                                onEdit,
                                onDelete,
                            }) {
  return (
    <article className={styles.productCard}>
      <div className={styles.productVisual}>
        <span className={styles.productCategory}>{category}</span>
      </div>

      <div className={styles.productDetails}>
        <h2>{name}</h2>

        <div className={styles.productSummary}>
          <span className={styles.productPrice}>
            {formatCurrency(price)}
          </span>
          <span>{quantity}un</span>
        </div>

        <div className={styles.productActions}>
          <DefaultButton type='button' variant='secondary' onClick={onEdit}>
            Editar
          </DefaultButton>

          <DefaultButton type='button' variant='danger' onClick={onDelete}>
            Excluir
          </DefaultButton>
        </div>
      </div>
    </article>
  );
}
