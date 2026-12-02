const API_URL = (import.meta.env.VITE_API_URL ?? '/api').replace(/\/$/, '');

export const NETWORK_ERROR_MESSAGE = 'Não foi possível conectar ao servidor.';

interface ApiErrorBody {
  erros?: string[];
  campos?: { campo: string; mensagem: string }[];
}

/** Erro devolvido pela API, com as mensagens já prontas para exibição. */
export class ApiError extends Error {
  readonly status: number;
  readonly messages: string[];
  /** Mensagens por campo (ex.: `{ nome: 'O nome é obrigatório.' }`). */
  readonly fieldErrors: Record<string, string>;

  constructor(status: number, messages: string[], fieldErrors: Record<string, string> = {}) {
    super(messages.join(' '));
    this.name = 'ApiError';
    this.status = status;
    this.messages = messages;
    this.fieldErrors = fieldErrors;
  }
}

/** Falha de rede: servidor fora do ar, sem conexão, CORS etc. */
export class NetworkError extends Error {
  constructor() {
    super(NETWORK_ERROR_MESSAGE);
    this.name = 'NetworkError';
  }
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
  body?: unknown;
  signal?: AbortSignal;
  /** Mensagem usada quando a API não informa o motivo do erro. */
  fallbackMessage: string;
}

export async function request<T>(path: string, options: RequestOptions): Promise<T> {
  const { method = 'GET', body, signal, fallbackMessage } = options;

  let response: Response;

  try {
    response = await fetch(`${API_URL}${path}`, {
      method,
      signal,
      headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch (error) {
    if (isAbortError(error)) {
      throw error;
    }

    throw new NetworkError();
  }

  if (!response.ok) {
    const errorBody = (await response.json().catch(() => null)) as ApiErrorBody | null;
    const messages = errorBody?.erros?.length ? errorBody.erros : [fallbackMessage];
    const fieldErrors = Object.fromEntries(
      (errorBody?.campos ?? []).map(({ campo, mensagem }) => [campo, mensagem]),
    );

    throw new ApiError(response.status, messages, fieldErrors);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

export function isAbortError(error: unknown): boolean {
  return error instanceof DOMException && error.name === 'AbortError';
}

/** Converte qualquer erro em uma mensagem amigável. */
export function getErrorMessage(error: unknown, fallbackMessage: string): string {
  if (error instanceof ApiError || error instanceof NetworkError) {
    return error.message;
  }

  return fallbackMessage;
}
