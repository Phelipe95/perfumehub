import { useState, type FormEvent } from 'react';
import { DefaultButton } from '../../components/DefaultButton';
import { Modal } from '../../components/Modal';
import { useToast } from '../../contexts/ToastContext';
import { useCatalog } from '../../hooks/useCatalog';
import { useDocumentTitle } from '../../hooks/useDocumentTitle';
import type { Category, CategoryRequest } from '../../models/category';
import { getErrorMessage } from '../../services/api';
import { createCategory, deleteCategory, updateCategory } from '../../services/categoryService';
import styles from './styles.module.css';

const NAME_MAX_LENGTH = 100;
const DESCRIPTION_MAX_LENGTH = 255;

function toRequest(name: string, description: string): CategoryRequest | null {
  const nome = name.trim();
  if (nome === '') return null;

  const descricao = description.trim();
  return { nome, descricao: descricao === '' ? null : descricao };
}

export function Categories() {
  useDocumentTitle('Categorias');

  const catalog = useCatalog();
  const { categories, products, loading, error } = catalog;
  const { showToast } = useToast();

  const [newName, setNewName] = useState('');
  const [newDescription, setNewDescription] = useState('');
  const [creating, setCreating] = useState(false);
  const [createError, setCreateError] = useState('');

  const [editingId, setEditingId] = useState<number | null>(null);
  const [editName, setEditName] = useState('');
  const [editDescription, setEditDescription] = useState('');
  const [savingEdit, setSavingEdit] = useState(false);
  const [editError, setEditError] = useState('');

  const [deleting, setDeleting] = useState<Category | null>(null);
  const [deletingBusy, setDeletingBusy] = useState(false);
  const [deleteError, setDeleteError] = useState('');

  const productCount = new Map<number, number>();
  for (const product of products) {
    productCount.set(product.categoryId, (productCount.get(product.categoryId) ?? 0) + 1);
  }

  const sortedCategories = [...categories].sort((a, b) =>
    a.name.localeCompare(b.name, 'pt-BR', { sensitivity: 'base' }),
  );

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (creating) return;

    const data = toRequest(newName, newDescription);
    if (!data) {
      setCreateError('Informe o nome da categoria.');
      return;
    }

    setCreating(true);
    setCreateError('');

    try {
      const category = await createCategory(data);
      catalog.upsertCategory(category);
      setNewName('');
      setNewDescription('');
      showToast(`Categoria "${category.name}" criada.`);
    } catch (failure) {
      setCreateError(getErrorMessage(failure, 'Não foi possível criar a categoria.'));
    } finally {
      setCreating(false);
    }
  }

  function startEditing(category: Category) {
    setEditingId(category.id);
    setEditName(category.name);
    setEditDescription(category.description ?? '');
    setEditError('');
  }

  function cancelEditing() {
    setEditingId(null);
    setEditError('');
  }

  async function handleUpdate(event: FormEvent<HTMLFormElement>, category: Category) {
    event.preventDefault();
    if (savingEdit) return;

    const data = toRequest(editName, editDescription);
    if (!data) {
      setEditError('Informe o nome da categoria.');
      return;
    }

    setSavingEdit(true);
    setEditError('');

    try {
      const updated = await updateCategory(category.id, data);
      catalog.upsertCategory(updated);
      setEditingId(null);
      showToast('Categoria atualizada.');
    } catch (failure) {
      setEditError(getErrorMessage(failure, 'Não foi possível atualizar a categoria.'));
    } finally {
      setSavingEdit(false);
    }
  }

  async function handleDelete() {
    if (!deleting || deletingBusy) return;

    setDeletingBusy(true);
    setDeleteError('');

    try {
      await deleteCategory(deleting.id);
      catalog.removeCategory(deleting.id);
      showToast(`Categoria "${deleting.name}" excluída.`);
      setDeleting(null);
    } catch (failure) {
      setDeleteError(getErrorMessage(failure, 'Não foi possível excluir a categoria.'));
    } finally {
      setDeletingBusy(false);
    }
  }

  function renderList() {
    if (loading) {
      return <p role='status'>Carregando categorias...</p>;
    }

    if (error) {
      return (
        <div className={styles.message} role='alert'>
          <p>{error}</p>
          <DefaultButton variant='primary' onClick={catalog.reload}>
            Tentar novamente
          </DefaultButton>
        </div>
      );
    }

    if (sortedCategories.length === 0) {
      return (
        <p className={styles.message} role='status'>
          Nenhuma categoria cadastrada ainda.
        </p>
      );
    }

    return (
      <ul className={styles.list}>
        {sortedCategories.map((category) => {
          const count = productCount.get(category.id) ?? 0;

          if (editingId === category.id) {
            return (
              <li key={category.id} className={styles.item}>
                <form
                  className={styles.editForm}
                  onSubmit={(event) => handleUpdate(event, category)}
                >
                  <fieldset disabled={savingEdit}>
                    <label>
                      <span>Nome</span>
                      <input
                        required
                        autoFocus
                        maxLength={NAME_MAX_LENGTH}
                        value={editName}
                        onChange={(event) => setEditName(event.target.value)}
                      />
                    </label>
                    <label>
                      <span>Descrição (opcional)</span>
                      <input
                        maxLength={DESCRIPTION_MAX_LENGTH}
                        value={editDescription}
                        onChange={(event) => setEditDescription(event.target.value)}
                      />
                    </label>

                    {editError && <p role='alert'>{editError}</p>}

                    <div className={styles.actions}>
                      <DefaultButton onClick={cancelEditing}>Cancelar</DefaultButton>
                      <DefaultButton type='submit' variant='primary'>
                        {savingEdit ? 'Salvando...' : 'Salvar'}
                      </DefaultButton>
                    </div>
                  </fieldset>
                </form>
              </li>
            );
          }

          return (
            <li key={category.id} className={styles.item}>
              <div className={styles.info}>
                <h2>{category.name}</h2>
                {category.description && <p>{category.description}</p>}
                <small>
                  {count === 0 ? 'Nenhum produto' : count === 1 ? '1 produto' : `${count} produtos`}
                </small>
              </div>

              <div className={styles.actions}>
                <DefaultButton onClick={() => startEditing(category)} disabled={editingId !== null}>
                  Editar
                </DefaultButton>
                <DefaultButton
                  variant='danger'
                  disabled={count > 0 || editingId !== null}
                  title={count > 0 ? 'Categorias com produtos não podem ser excluídas.' : undefined}
                  onClick={() => {
                    setDeleteError('');
                    setDeleting(category);
                  }}
                >
                  Excluir
                </DefaultButton>
              </div>
            </li>
          );
        })}
      </ul>
    );
  }

  return (
    <section aria-labelledby='categories-title'>
      <div className={styles.header}>
        <h1 id='categories-title'>Categorias</h1>
        <p>Organize os produtos da sua perfumaria.</p>
      </div>

      <form className={styles.createForm} onSubmit={handleCreate}>
        <fieldset disabled={creating || loading || Boolean(error)}>
          <label>
            <span>Nova categoria</span>
            <input
              required
              maxLength={NAME_MAX_LENGTH}
              placeholder='Ex.: Amadeirados'
              value={newName}
              onChange={(event) => setNewName(event.target.value)}
            />
          </label>
          <label>
            <span>Descrição (opcional)</span>
            <input
              maxLength={DESCRIPTION_MAX_LENGTH}
              value={newDescription}
              onChange={(event) => setNewDescription(event.target.value)}
            />
          </label>
          <DefaultButton type='submit' variant='primary'>
            {creating ? 'Criando...' : 'Criar categoria'}
          </DefaultButton>
        </fieldset>
        {createError && <p role='alert'>{createError}</p>}
      </form>

      {renderList()}

      <Modal
        open={deleting !== null}
        title='Excluir categoria'
        titleId='delete-category-title'
        busy={deletingBusy}
        onClose={() => setDeleting(null)}
      >
        <div className={styles.dialogContent}>
          <p>
            Deseja excluir a categoria <strong>{deleting?.name}</strong>?
          </p>

          {deleteError && <p role='alert'>{deleteError}</p>}

          <div className={styles.actions}>
            <DefaultButton disabled={deletingBusy} onClick={() => setDeleting(null)}>
              Cancelar
            </DefaultButton>
            <DefaultButton variant='danger' disabled={deletingBusy} onClick={handleDelete}>
              {deletingBusy ? 'Excluindo...' : 'Excluir'}
            </DefaultButton>
          </div>
        </div>
      </Modal>
    </section>
  );
}
