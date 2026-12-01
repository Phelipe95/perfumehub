import { useState } from 'react';
import { deleteProduct } from '../../services/productService';
import { Modal } from '../Modal';
import { DefaultButton } from '../DefaultButton';
import styles from './styles.module.css';

export function DeleteProductDialog({
                                        dialogRef,
                                        product,
                                        onProductDeleted,
                                        onClose,
                                    }) {
    const [deletingProduct, setDeletingProduct] = useState(false);
    const [deleteError, setDeleteError] = useState('');

    async function handleDelete() {
        if (deletingProduct || !product) return;

        setDeletingProduct(true);
        setDeleteError('');

        try {
            await deleteProduct(product.id);
        } catch (failure) {
            setDeleteError(
                failure instanceof TypeError
                    ? 'Não foi possível conectar ao servidor.'
                    : failure.message,
            );
            return;
        } finally {
            setDeletingProduct(false);
        }

        onProductDeleted(product.id);
        dialogRef.current.close();
    }

    return (
        <Modal
            dialogRef={dialogRef}
            title='Excluir produto'
            titleId='delete-product-title'
            isSaving={deletingProduct}
            onClose={() => {
                setDeleteError('');
                onClose();
            }}
        >
            <div className={styles.content}>
                <p>
                    Deseja excluir o produto <strong>{product?.name}</strong>?
                    {' '}Essa ação não pode ser desfeita.
                </p>

                {deleteError && <p role='alert'>{deleteError}</p>}

                <div className={styles.actions}>
                    <DefaultButton
                        type='button'
                        variant='secondary'
                        disabled={deletingProduct}
                        onClick={() => dialogRef.current.close()}
                    >
                        Cancelar
                    </DefaultButton>

                    <DefaultButton
                        type='button'
                        variant='danger'
                        disabled={deletingProduct || !product}
                        onClick={handleDelete}
                    >
                        {deletingProduct ? 'Excluindo...' : 'Excluir'}
                    </DefaultButton>
                </div>
            </div>
        </Modal>
    );
}