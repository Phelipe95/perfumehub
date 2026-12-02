import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { createPurchase } from '../../services/purchaseService';
import { makeProduct } from '../../test/factories';
import { PurchaseForm } from '.';

vi.mock('../../services/purchaseService', () => ({
  createPurchase: vi.fn(),
}));

const createPurchaseMock = vi.mocked(createPurchase);

const products = [
  makeProduct({ id: 1, name: 'Âmbar Noir' }),
  makeProduct({ id: 2, name: 'Floral Rosé' }),
];

function renderForm() {
  const onSaved = vi.fn();
  const onBusyChange = vi.fn();
  render(<PurchaseForm products={products} onSaved={onSaved} onBusyChange={onBusyChange} />);
  return { onSaved, onBusyChange };
}

async function fillItem(search: string, optionName: RegExp, cost: string, quantity?: string) {
  await userEvent.type(screen.getByRole('combobox'), search);
  await userEvent.click(screen.getByRole('option', { name: optionName }));

  const costInput = screen.getByLabelText('Custo de compra por unidade (R$)');
  await userEvent.clear(costInput);
  await userEvent.type(costInput, cost);

  if (quantity) {
    const quantityInput = screen.getByLabelText('Quantidade comprada');
    await userEvent.clear(quantityInput);
    await userEvent.type(quantityInput, quantity);
  }
}

function itemsSection() {
  return screen.getByRole('region', { name: 'Produtos adicionados à compra' });
}

describe('PurchaseForm', () => {
  beforeEach(() => {
    createPurchaseMock.mockReset();
  });

  it('não mostra "Cancelar" enquanto não há itens', () => {
    renderForm();

    expect(screen.queryByRole('button', { name: 'Cancelar' })).not.toBeInTheDocument();
  });

  it('exige selecionar um produto da lista', async () => {
    renderForm();

    await userEvent.type(screen.getByRole('combobox'), 'ambar');
    await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }));

    expect(screen.getByRole('alert')).toHaveTextContent('Selecione um produto');
  });

  it('soma itens iguais e calcula o total em centavos', async () => {
    renderForm();

    await fillItem('ambar', /Âmbar Noir/, '0.10', '2');
    await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }));

    await userEvent.click(screen.getByRole('button', { name: 'Adicionar produto' }));
    await fillItem('ambar', /Âmbar Noir/, '0,1');
    await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }));

    const cards = within(itemsSection()).getAllByRole('article');
    expect(cards).toHaveLength(1);
    expect(cards[0]).toHaveTextContent('3 un.');
    expect(screen.getByText(/Total da compra/)).toHaveTextContent('R$ 0,30');
  });

  it('permite editar um item', async () => {
    renderForm();

    await fillItem('ambar', /Âmbar Noir/, '10');
    await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }));

    await userEvent.click(screen.getByRole('button', { name: 'Editar Âmbar Noir' }));
    const quantityInput = screen.getByLabelText('Quantidade comprada');
    await userEvent.clear(quantityInput);
    await userEvent.type(quantityInput, '4');
    await userEvent.click(screen.getByRole('button', { name: 'Atualizar item' }));

    expect(within(itemsSection()).getByRole('article')).toHaveTextContent('4 un.');
    expect(screen.getByText(/Total da compra/)).toHaveTextContent('R$ 40,00');
  });

  it('inclui automaticamente o item preenchido ao registrar a compra', async () => {
    createPurchaseMock.mockResolvedValue([
      { id: 10, produtoId: 2, dataCompra: '2026-01-01', quantidade: 3, custoUnitario: 25.5 },
    ]);
    const { onSaved, onBusyChange } = renderForm();

    await fillItem('floral', /Floral Rosé/, '25,5', '3');
    await userEvent.click(screen.getByRole('button', { name: 'Registrar compra' }));

    expect(createPurchaseMock).toHaveBeenCalledWith({
      dataCompra: expect.stringMatching(/^\d{4}-\d{2}-\d{2}$/),
      itens: [{ produtoId: 2, quantidade: 3, custoUnitario: '25.50' }],
    });
    expect(onSaved).toHaveBeenCalled();
    expect(onBusyChange).toHaveBeenNthCalledWith(1, true);
    expect(onBusyChange).toHaveBeenLastCalledWith(false);
  });

  it('não envia compra sem itens', async () => {
    renderForm();

    await userEvent.click(screen.getByRole('button', { name: 'Registrar compra' }));

    expect(screen.getByRole('alert')).toHaveTextContent('Adicione ao menos um produto');
    expect(createPurchaseMock).not.toHaveBeenCalled();
  });

  it('recusa data no futuro', async () => {
    renderForm();

    await fillItem('ambar', /Âmbar Noir/, '10');
    await userEvent.click(screen.getByRole('button', { name: 'Salvar item' }));

    const dateInput = screen.getByLabelText('Data da compra');
    await userEvent.clear(dateInput);
    await userEvent.type(dateInput, '2999-01-01');
    await userEvent.click(screen.getByRole('button', { name: 'Registrar compra' }));

    expect(screen.getByRole('alert')).toHaveTextContent('não pode estar no futuro');
    expect(createPurchaseMock).not.toHaveBeenCalled();
  });
});
