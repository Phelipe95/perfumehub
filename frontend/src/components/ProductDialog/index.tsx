import { useState } from 'react';
import type { Category } from '../../models/category';
import type { Product } from '../../models/product';
import { Modal } from '../Modal';
import { ProductForm } from '../ProductForm';

interface ProductDialogProps {
  open: boolean;
  /** Produto em edição; `null` para cadastro. */
  product: Product | null;
  categories: Category[];
  onCategoryCreated: (category: Category) => void;
  onSaved: (product: Product, mode: 'created' | 'updated') => void;
  onClose: () => void;
}

export function ProductDialog({
  open,
  product,
  categories,
  onCategoryCreated,
  onSaved,
  onClose,
}: ProductDialogProps) {
  const [busy, setBusy] = useState(false);

  return (
    <Modal
      open={open}
      title={product ? 'Editar produto' : 'Novo produto'}
      titleId='product-dialog-title'
      busy={busy}
      onClose={onClose}
    >
      <ProductForm
        product={product}
        categories={categories}
        onCategoryCreated={onCategoryCreated}
        onBusyChange={setBusy}
        onSaved={(saved) => onSaved(saved, product ? 'updated' : 'created')}
      />
    </Modal>
  );
}
