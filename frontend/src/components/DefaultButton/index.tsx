import type { ButtonHTMLAttributes } from 'react';
import styles from './styles.module.css';

type ButtonVariant = 'primary' | 'secondary' | 'danger';

interface DefaultButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant;
}

export function DefaultButton({
  children,
  variant = 'secondary',
  type = 'button',
  className,
  ...props
}: DefaultButtonProps) {
  return (
    <button
      type={type}
      className={className ? `${styles[variant]} ${className}` : styles[variant]}
      {...props}
    >
      {children}
    </button>
  );
}
