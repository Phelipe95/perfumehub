import { useId, useState, type KeyboardEvent } from 'react';
import type { Product } from '../../models/product';
import { includesNormalized, normalizeText } from '../../utils/normalizeText';
import styles from './styles.module.css';

export const MAX_SUGGESTIONS = 8;

interface ProductSearchProps {
  id: string;
  products: Product[];
  search: string;
  selectedProduct: Product | null;
  onSearchChange: (value: string) => void;
  onSelect: (product: Product) => void;
  disabled?: boolean;
}

/**
 * Campo de busca com sugestões no padrão ARIA "combobox": setas navegam,
 * Enter seleciona e Esc fecha a lista. Só sugere produtos ativos.
 */
export function ProductSearch({
  id,
  products,
  search,
  selectedProduct,
  onSearchChange,
  onSelect,
  disabled = false,
}: ProductSearchProps) {
  const listId = useId();
  const [open, setOpen] = useState(false);
  const [activeIndex, setActiveIndex] = useState(-1);

  const hasQuery = normalizeText(search) !== '';

  const suggestions =
    !hasQuery || selectedProduct
      ? []
      : products
          .filter((product) => product.active && includesNormalized(product.name, search))
          .slice(0, MAX_SUGGESTIONS);

  const expanded = open && suggestions.length > 0;
  const showEmpty = open && hasQuery && !selectedProduct && suggestions.length === 0;

  function select(product: Product) {
    onSelect(product);
    setOpen(false);
    setActiveIndex(-1);
  }

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    switch (event.key) {
      case 'ArrowDown':
        if (suggestions.length === 0) return;
        event.preventDefault();
        setOpen(true);
        setActiveIndex((current) => (current + 1) % suggestions.length);
        break;
      case 'ArrowUp':
        if (suggestions.length === 0) return;
        event.preventDefault();
        setOpen(true);
        setActiveIndex((current) => (current <= 0 ? suggestions.length - 1 : current - 1));
        break;
      case 'Enter':
        if (expanded && activeIndex >= 0) {
          // Evita que o Enter envie o formulário enquanto escolhe uma sugestão.
          event.preventDefault();
          select(suggestions[activeIndex]);
        }
        break;
      case 'Escape':
        if (expanded) {
          // Fecha só a lista, sem fechar o modal.
          event.preventDefault();
          event.stopPropagation();
          setOpen(false);
          setActiveIndex(-1);
        }
        break;
    }
  }

  const optionId = (index: number) => `${listId}-option-${index}`;

  return (
    <div className={styles.productSearch}>
      <label htmlFor={id}>Buscar produto</label>

      <input
        id={id}
        type='search'
        role='combobox'
        autoComplete='off'
        placeholder='Digite o nome do produto'
        aria-autocomplete='list'
        aria-expanded={expanded}
        aria-controls={listId}
        aria-activedescendant={expanded && activeIndex >= 0 ? optionId(activeIndex) : undefined}
        disabled={disabled}
        value={search}
        onChange={(event) => {
          onSearchChange(event.target.value);
          setOpen(true);
          setActiveIndex(-1);
        }}
        onFocus={() => setOpen(true)}
        onBlur={() => {
          setOpen(false);
          setActiveIndex(-1);
        }}
        onKeyDown={handleKeyDown}
      />

      <ul id={listId} role='listbox' className={styles.suggestions} hidden={!expanded}>
        {suggestions.map((product, index) => (
          <li
            key={product.id}
            id={optionId(index)}
            role='option'
            aria-selected={index === activeIndex}
            className={index === activeIndex ? styles.active : undefined}
            // mousedown evita que o blur do campo feche a lista antes do clique.
            onMouseDown={(event) => event.preventDefault()}
            onClick={() => select(product)}
          >
            <span>{product.name}</span>
            <small>{product.categoryName}</small>
          </li>
        ))}
      </ul>

      {showEmpty && <p role='status'>Nenhum produto ativo encontrado.</p>}
    </div>
  );
}
