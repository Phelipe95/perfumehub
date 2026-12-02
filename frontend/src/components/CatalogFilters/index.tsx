import type { Category } from '../../models/category';
import type { CatalogFilterState, ProductSort, StatusFilter } from '../../utils/catalog';
import styles from './styles.module.css';

interface CatalogFiltersProps {
  categories: Category[];
  filters: CatalogFilterState;
  onChange: (filters: CatalogFilterState) => void;
}

const sortOptions: { value: ProductSort; label: string }[] = [
  { value: 'name-asc', label: 'Nome (A–Z)' },
  { value: 'price-asc', label: 'Menor preço' },
  { value: 'price-desc', label: 'Maior preço' },
  { value: 'stock-asc', label: 'Menor estoque' },
  { value: 'stock-desc', label: 'Maior estoque' },
];

const statusOptions: { value: StatusFilter; label: string }[] = [
  { value: 'active', label: 'Ativos' },
  { value: 'inactive', label: 'Inativos' },
  { value: 'all', label: 'Todos' },
];

export function CatalogFilters({ categories, filters, onChange }: CatalogFiltersProps) {
  function update<K extends keyof CatalogFilterState>(key: K, value: CatalogFilterState[K]) {
    onChange({ ...filters, [key]: value });
  }

  return (
    <div className={styles.catalogFilters}>
      <label className={styles.searchField}>
        <span>Buscar produto</span>
        <input
          type='search'
          placeholder='Digite o nome do produto'
          value={filters.search}
          onChange={(event) => update('search', event.target.value)}
        />
      </label>

      <label className={styles.field}>
        <span>Categoria</span>
        <select
          value={filters.categoryId}
          onChange={(event) => update('categoryId', event.target.value)}
        >
          <option value=''>Todas as categorias</option>
          {categories.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>
      </label>

      <label className={styles.field}>
        <span>Situação</span>
        <select
          value={filters.status}
          onChange={(event) => update('status', event.target.value as StatusFilter)}
        >
          {statusOptions.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      </label>

      <label className={styles.field}>
        <span>Ordenar por</span>
        <select
          value={filters.sort}
          onChange={(event) => update('sort', event.target.value as ProductSort)}
        >
          {sortOptions.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      </label>
    </div>
  );
}
