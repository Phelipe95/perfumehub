import { MAX_QUANTITY, type QuantityValue } from '../../utils/purchaseItem';
import styles from './styles.module.css';

interface QuantityInputProps {
  id: string;
  name?: string;
  value: QuantityValue;
  onChange: (value: QuantityValue) => void;
  disabled?: boolean;
}

export function QuantityInput({ id, name, value, onChange, disabled = false }: QuantityInputProps) {
  return (
    <div className={styles.quantityControl}>
      <button
        type='button'
        aria-label='Diminuir quantidade'
        disabled={disabled || value === '' || value <= 1}
        onClick={() => onChange(Math.max(1, Number(value) - 1))}
      >
        −
      </button>

      <input
        id={id}
        name={name}
        type='number'
        inputMode='numeric'
        min='1'
        max={MAX_QUANTITY}
        step='1'
        required
        disabled={disabled}
        value={value}
        onChange={(event) => {
          const inputValue = event.target.value;
          onChange(inputValue === '' ? '' : Number(inputValue));
        }}
      />

      <button
        type='button'
        aria-label='Aumentar quantidade'
        disabled={disabled || (value !== '' && value >= MAX_QUANTITY)}
        onClick={() => onChange(value === '' ? 1 : Math.min(MAX_QUANTITY, value + 1))}
      >
        +
      </button>
    </div>
  );
}
