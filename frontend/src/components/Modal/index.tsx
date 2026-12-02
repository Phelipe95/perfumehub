import { useEffect, useRef } from 'react';
import type { ReactNode } from 'react';
import { DefaultButton } from '../DefaultButton';
import styles from './styles.module.css';

interface ModalProps {
  open: boolean;
  title: string;
  titleId: string;
  onClose: () => void;
  /** Enquanto verdadeiro, o modal não pode ser fechado (salvamento em andamento). */
  busy?: boolean;
  children: ReactNode;
}

/**
 * Modal controlado por `open`. O conteúdo só é montado enquanto aberto,
 * então os formulários começam limpos a cada abertura.
 */
export function Modal({ open, title, titleId, onClose, busy = false, children }: ModalProps) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;

    if (open && !dialog.open) {
      dialog.showModal();
    } else if (!open && dialog.open) {
      dialog.close();
    }
  }, [open]);

  function requestClose() {
    if (!busy) onClose();
  }

  return (
    <dialog
      ref={dialogRef}
      className={styles.modal}
      aria-labelledby={titleId}
      aria-busy={busy}
      onCancel={(event) => {
        // Tecla Esc: o estado `open` do pai decide se o modal fecha.
        event.preventDefault();
        requestClose();
      }}
    >
      {open && (
        <>
          <div className={styles.header}>
            <h2 id={titleId}>{title}</h2>

            <DefaultButton onClick={requestClose} disabled={busy}>
              Fechar
            </DefaultButton>
          </div>

          {children}
        </>
      )}
    </dialog>
  );
}
