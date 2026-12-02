import { useState } from 'react';
import type { Category } from '../../models/category';
import { getErrorMessage } from '../../services/api';
import { createCategory } from '../../services/categoryService';
import { DefaultButton } from '../DefaultButton';
import styles from './styles.module.css';

interface CategoryRegistrationProps {
  categories: Category[];
  value: string;
  onChange: (categoryId: string) => void;
  onCategoryCreated: (category: Category) => void;
  saving: boolean;
  onSavingChange: (saving: boolean) => void;
  /** Bloqueia os campos enquanto o formulário pai está salvando. */
  disabled?: boolean;
}

/** Seleção de categoria com opção de criar uma nova sem sair do formulário. */
export function CategoryRegistration({
  categories,
  value,
  onChange,
  onCategoryCreated,
  saving,
  onSavingChange,
  disabled = false,
}: CategoryRegistrationProps) {
  const [showNewCategory, setShowNewCategory] = useState(false);
  const [categoryName, setCategoryName] = useState('');
  const [categoryError, setCategoryError] = useState('');

  const isBusy = disabled || saving;

  async function handleSaveCategory() {
    if (isBusy) return;

    const name = categoryName.trim();

    if (!name) {
      setCategoryError('Informe o nome da categoria.');
      return;
    }

    onSavingChange(true);
    setCategoryError('');

    try {
      const createdCategory = await createCategory({ nome: name, descricao: null });

      onCategoryCreated(createdCategory);
      onChange(String(createdCategory.id));
      setCategoryName('');
      setShowNewCategory(false);
    } catch (failure) {
      setCategoryError(getErrorMessage(failure, 'Não foi possível salvar a categoria.'));
    } finally {
      onSavingChange(false);
    }
  }

  return (
    <div className={styles.categoryRegistration}>
      <label htmlFor='product-category'>Categoria</label>

      <div className={styles.categorySelection}>
        <select
          id='product-category'
          name='categoriaId'
          value={value}
          onChange={(event) => onChange(event.target.value)}
          disabled={isBusy}
          required
        >
          <option value='' disabled>
            Selecione uma categoria
          </option>

          {categories.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>

        <DefaultButton
          variant='secondary'
          aria-expanded={showNewCategory}
          aria-controls='new-category-registration'
          onClick={() => {
            setShowNewCategory((current) => !current);
            setCategoryError('');
          }}
          disabled={isBusy}
        >
          {showNewCategory ? 'Cancelar' : 'Criar categoria'}
        </DefaultButton>
      </div>

      {showNewCategory && (
        <div id='new-category-registration' className={styles.newCategory}>
          <label htmlFor='new-category-name'>Nome da nova categoria</label>

          <div className={styles.categoryNameRow}>
            <input
              id='new-category-name'
              type='text'
              maxLength={100}
              placeholder='Ex.: Feminino'
              value={categoryName}
              onChange={(event) => setCategoryName(event.target.value)}
              onKeyDown={(event) => {
                // Enter salva a categoria em vez de enviar o formulário do produto.
                if (event.key === 'Enter') {
                  event.preventDefault();
                  handleSaveCategory();
                }
              }}
              disabled={isBusy}
            />

            <DefaultButton variant='primary' onClick={handleSaveCategory} disabled={isBusy}>
              {saving ? 'Salvando...' : 'Salvar'}
            </DefaultButton>
          </div>

          {categoryError && <p role='alert'>{categoryError}</p>}
        </div>
      )}
    </div>
  );
}
