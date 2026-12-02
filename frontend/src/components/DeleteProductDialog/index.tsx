import { useState } from 'react';
import type { Product } from '../../models/product';
import { getErrorMessage } from '../../services/api';
import { deleteProduct } from '../../services/productService';
import { DefaultButton } from '../DefaultButton';
import { Modal } from '../Modal';
import styles from './styles.module.css';

interface DeleteProductDialogProps {
  product: Product | null;
  onDeleted: (product: Product) => void;
  onClose: () => void;
}

export function DeleteProductDialog({ product, onDeleted, onClose }: DeleteProductDialogProps) {
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState('');

  async function handleDelete() {
    if (deleting || !product) return;

    setDeleting(true);
    setError('');

    try {
      await deleteProduct(product.id);
      setDeleting(false);
      onDeleted(product);
    } catch (failure) {
      setError(getErrorMessage(failure, 'Não foi possível excluir o produto.'));
      setDeleting(false);
    }
  }

  return (
    <Modal
      open={product !== null}
      title='Excluir produto'
      titleId='delete-product-title'
      busy={deleting}
      onClose={() => {
        setError('');
        onClose();
      }}
    >
      <div className={styles.content}>
        <p>
          Deseja excluir o produto <strong>{product?.name}</strong>? Essa ação não pode ser
          desfeita.
        </p>

        {error && <p role='alert'>{error}</p>}

        <div className={styles.actions}>
          <DefaultButton
            variant='secondary'
            disabled={deleting}
            onClick={() => {
              setError('');
              onClose();
            }}
          >
            Cancelar
          </DefaultButton>

          <DefaultButton variant='danger' disabled={deleting} onClick={handleDelete}>
            {deleting ? 'Excluindo...' : 'Excluir'}
          </DefaultButton>
        </div>
      </div>
    </Modal>
  );
}
