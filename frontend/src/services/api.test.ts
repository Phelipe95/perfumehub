import { ApiError, NETWORK_ERROR_MESSAGE, NetworkError, getErrorMessage, request } from './api';

function jsonResponse(status: number, body: unknown) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  });
}

describe('request', () => {
  const fetchMock = vi.fn<typeof fetch>();

  beforeEach(() => {
    fetchMock.mockReset();
    vi.stubGlobal('fetch', fetchMock);
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('envia JSON e devolve o corpo da resposta', async () => {
    fetchMock.mockResolvedValue(jsonResponse(200, { id: 1 }));

    const result = await request<{ id: number }>('/produtos', {
      method: 'POST',
      body: { nome: 'Âmbar' },
      fallbackMessage: 'erro',
    });

    expect(result).toEqual({ id: 1 });
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe('/api/produtos');
    expect(init?.method).toBe('POST');
    expect(init?.body).toBe('{"nome":"Âmbar"}');
    expect(init?.headers).toEqual({ 'Content-Type': 'application/json' });
  });

  it('devolve undefined em 204', async () => {
    fetchMock.mockResolvedValue(new Response(null, { status: 204 }));

    await expect(
      request('/produtos/1', { method: 'DELETE', fallbackMessage: 'erro' }),
    ).resolves.toBeUndefined();
  });

  it('converte o corpo de erro da API em ApiError', async () => {
    fetchMock.mockResolvedValue(
      jsonResponse(400, {
        erros: ['O nome é obrigatório.'],
        campos: [{ campo: 'nome', mensagem: 'O nome é obrigatório.' }],
      }),
    );

    const error = await request('/produtos', { fallbackMessage: 'erro' }).then(
      () => null,
      (failure: unknown) => failure as ApiError,
    );

    if (!error) throw new Error('A requisição deveria falhar.');

    expect(error).toBeInstanceOf(ApiError);
    expect(error.status).toBe(400);
    expect(error.message).toBe('O nome é obrigatório.');
    expect(error.fieldErrors).toEqual({ nome: 'O nome é obrigatório.' });
  });

  it('usa a mensagem padrão quando o erro não tem corpo', async () => {
    fetchMock.mockResolvedValue(new Response('falha', { status: 502 }));

    await expect(request('/produtos', { fallbackMessage: 'Falhou.' })).rejects.toThrow('Falhou.');
  });

  it('transforma falha de rede em NetworkError', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'));

    await expect(request('/produtos', { fallbackMessage: 'erro' })).rejects.toBeInstanceOf(
      NetworkError,
    );
  });

  it('repassa o cancelamento sem convertê-lo', async () => {
    fetchMock.mockRejectedValue(new DOMException('aborted', 'AbortError'));

    await expect(request('/produtos', { fallbackMessage: 'erro' })).rejects.toHaveProperty(
      'name',
      'AbortError',
    );
  });
});

describe('getErrorMessage', () => {
  it('usa a mensagem de erros conhecidos e o fallback para os demais', () => {
    expect(getErrorMessage(new ApiError(409, ['Conflito.']), 'x')).toBe('Conflito.');
    expect(getErrorMessage(new NetworkError(), 'x')).toBe(NETWORK_ERROR_MESSAGE);
    expect(getErrorMessage(new Error('interno'), 'Fallback.')).toBe('Fallback.');
  });
});
