import { useState } from "react";
import { Modal } from '../Modal';
import { ProductForm } from '../ProductForm';

export function ProductDialog({
                                dialogRef,
                                categories,
                                onCategoryCreated,
                                onProductCreated,
                                product = null,
                                onProductUpdated,
                                onClose,
}) {

  const [formKey, setFormKey] = useState(0);
  const [savingProduct, setSavingProduct] = useState(false);
  const [savingCategory, setSavingCategory] = useState(false);

  function handleProductCreated(createdProduct) {
    onProductCreated(createdProduct);
    dialogRef.current.close();
  }

  function handleProductUpdated(updatedProduct) {
    onProductUpdated(updatedProduct);
    dialogRef.current.close();
  }

  return (
      <Modal
          dialogRef={dialogRef}
          title={product ? 'Editar produto' : 'Novo produto'}
          titleId='product-dialog-title'
          onClose={() => {
              setFormKey((current) => current + 1);
              onClose();
          }}
          isSaving={savingProduct || savingCategory}
      >
        <ProductForm
            key={`${product?.id ?? 'new'}-${formKey}`}
            categories={categories}
            onCategoryCreated={onCategoryCreated}
            onProductCreated={handleProductCreated}
            savingProduct={savingProduct}
            setSavingProduct={setSavingProduct}
            savingCategory={savingCategory}
            setSavingCategory={setSavingCategory}
            product={product}
            onProductUpdated={handleProductUpdated}
        />
      </Modal>
  );
}
