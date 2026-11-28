import { Modal } from '../Modal';
import { PurchaseForm } from '../PurchaseForm';
import { useState } from 'react';

export function PurchaseDialog({
                                   dialogRef,
                                   products,
                                   onPurchaseCreated,
                               }) {
    const [formKey, setFormKey] = useState(0);
    const [savingPurchase, setSavingPurchase] = useState(false);

    function handlePurchaseCreated() {
        dialogRef.current.close();
        onPurchaseCreated();
    }

    return (
        <Modal
            dialogRef={dialogRef}
            title='Registrar compra'
            titleId='purchase-dialog-title'
            isSaving={savingPurchase}
            onClose={() => setFormKey((current) => current + 1)}
        >
            <PurchaseForm
                key={formKey}
                products={products}
                savingPurchase={savingPurchase}
                setSavingPurchase={setSavingPurchase}
                onPurchaseCreated={handlePurchaseCreated}
                onClose={() => dialogRef.current.close()}

            />
        </Modal>
    );
}