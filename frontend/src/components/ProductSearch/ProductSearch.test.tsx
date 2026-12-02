import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useState } from 'react';
import type { Product } from '../../models/product';
import { makeProduct } from '../../test/factories';
import { MAX_SUGGESTIONS, ProductSearch } from '.';

const products = [
  makeProduct({ id: 1, name: 'Âmbar Noir' }),
  makeProduct({ id: 2, name: 'Ambar Gold' }),
  makeProduct({ id: 3, name: 'Ambar Velho', active: false }),
  makeProduct({ id: 4, name: 'Floral' }),
];

function Harness({ items = products, onSelect = vi.fn() }) {
  const [search, setSearch] = useState('');
  const [selected, setSelected] = useState<Product | null>(null);

  return (
    <ProductSearch
      id='search'
      products={items}
      search={search}
      selectedProduct={selected}
      onSearchChange={(value) => {
        setSearch(value);
        setSelected(null);
      }}
      onSelect={(product) => {
        setSelected(product);
        setSearch(product.name);
        onSelect(product);
      }}
    />
  );
}

describe('ProductSearch', () => {
  it('sugere apenas produtos ativos, ignorando acentos', async () => {
    render(<Harness />);

    await userEvent.type(screen.getByRole('combobox'), 'ambar');

    const options = screen.getAllByRole('option');
    expect(options.map((option) => option.textContent)).toEqual([
      expect.stringContaining('Âmbar Noir'),
      expect.stringContaining('Ambar Gold'),
    ]);
  });

  it('navega com as setas e seleciona com Enter', async () => {
    const onSelect = vi.fn();
    render(<Harness onSelect={onSelect} />);

    const input = screen.getByRole('combobox');
    await userEvent.type(input, 'ambar');
    await userEvent.keyboard('{ArrowDown}{ArrowDown}');

    expect(screen.getAllByRole('option')[1]).toHaveAttribute('aria-selected', 'true');
    expect(input).toHaveAttribute('aria-activedescendant', screen.getAllByRole('option')[1].id);

    await userEvent.keyboard('{Enter}');

    expect(onSelect).toHaveBeenCalledWith(expect.objectContaining({ id: 2 }));
    expect(input).toHaveValue('Ambar Gold');
    expect(input).toHaveAttribute('aria-expanded', 'false');
  });

  it('ArrowUp a partir do topo vai para o último item', async () => {
    render(<Harness />);

    await userEvent.type(screen.getByRole('combobox'), 'ambar');
    await userEvent.keyboard('{ArrowUp}');

    expect(screen.getAllByRole('option')[1]).toHaveAttribute('aria-selected', 'true');
  });

  it('Esc fecha a lista', async () => {
    render(<Harness />);

    const input = screen.getByRole('combobox');
    await userEvent.type(input, 'ambar');
    expect(input).toHaveAttribute('aria-expanded', 'true');

    await userEvent.keyboard('{Escape}');

    expect(input).toHaveAttribute('aria-expanded', 'false');
  });

  it('seleciona com clique', async () => {
    const onSelect = vi.fn();
    render(<Harness onSelect={onSelect} />);

    await userEvent.type(screen.getByRole('combobox'), 'flo');
    await userEvent.click(screen.getByRole('option', { name: /Floral/ }));

    expect(onSelect).toHaveBeenCalledWith(expect.objectContaining({ id: 4 }));
  });

  it('limita a quantidade de sugestões', async () => {
    const many = Array.from({ length: 20 }, (_, index) =>
      makeProduct({ id: 100 + index, name: `Perfume ${index}` }),
    );
    render(<Harness items={many} />);

    await userEvent.type(screen.getByRole('combobox'), 'perfume');

    expect(screen.getAllByRole('option')).toHaveLength(MAX_SUGGESTIONS);
  });

  it('avisa quando nada é encontrado', async () => {
    render(<Harness />);

    await userEvent.type(screen.getByRole('combobox'), 'xyz');

    expect(screen.getByRole('status')).toHaveTextContent('Nenhum produto ativo encontrado.');
  });
});
