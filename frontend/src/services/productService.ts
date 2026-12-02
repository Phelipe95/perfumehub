import {
  toProduct,
  type Product,
  type ProductCreateRequest,
  type ProductResponse,
  type ProductUpdateRequest,
} from '../models/product';
import { request } from './api';

export async function getProducts(signal?: AbortSignal): Promise<Product[]> {
  const products = await request<ProductResponse[]>('/produtos', {
    signal,
    fallbackMessage: 'Não foi possível carregar os produtos.',
  });

  return products.map(toProduct);
}

export async function createProduct(data: ProductCreateRequest): Promise<Product> {
  const product = await request<ProductResponse>('/produtos', {
    method: 'POST',
    body: data,
    fallbackMessage: 'Não foi possível cadastrar o produto.',
  });

  return toProduct(product);
}

export async function updateProduct(id: number, data: ProductUpdateRequest): Promise<Product> {
  const product = await request<ProductResponse>(`/produtos/${id}`, {
    method: 'PUT',
    body: data,
    fallbackMessage: 'Não foi possível atualizar o produto.',
  });

  return toProduct(product);
}

export async function setProductActive(id: number, active: boolean): Promise<Product> {
  const product = await request<ProductResponse>(
    `/produtos/${id}/${active ? 'reativar' : 'inativar'}`,
    {
      method: 'PATCH',
      fallbackMessage: active
        ? 'Não foi possível reativar o produto.'
        : 'Não foi possível inativar o produto.',
    },
  );

  return toProduct(product);
}

export function deleteProduct(id: number): Promise<void> {
  return request<void>(`/produtos/${id}`, {
    method: 'DELETE',
    fallbackMessage: 'Não foi possível excluir o produto.',
  });
}
