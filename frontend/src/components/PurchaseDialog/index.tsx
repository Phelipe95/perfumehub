import { useState } from 'react';
import type { Product } from '../../models/product';
import type { StockEntryResponse } from '../../models/purchase';
import { Modal } from '../Modal';
import { PurchaseForm } from '../PurchaseForm';

interface PurchaseDialogProps {
  open: boolean;
  products: Product[];
  onSaved: (entries: StockEntryResponse[]) => void;
  onClose: () => void;
}

export function PurchaseDialog({ open, products, onSaved, onClose }: PurchaseDialogProps) {
  const [busy, setBusy] = useState(false);

  return (
    <Modal
      open={open}
      title='Registrar compra'
      titleId='purchase-dialog-title'
      busy={busy}
      onClose={onClose}
    >
      <PurchaseForm products={products} onBusyChange={setBusy} onSaved={onSaved} />
    </Modal>
  );
}
