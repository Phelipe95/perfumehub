import {
  toCategory,
  type Category,
  type CategoryRequest,
  type CategoryResponse,
} from '../models/category';
import { request } from './api';

export async function getCategories(signal?: AbortSignal): Promise<Category[]> {
  const categories = await request<CategoryResponse[]>('/categorias', {
    signal,
    fallbackMessage: 'Não foi possível carregar as categorias.',
  });

  return categories.map(toCategory);
}

export async function createCategory(data: CategoryRequest): Promise<Category> {
  const category = await request<CategoryResponse>('/categorias', {
    method: 'POST',
    body: data,
    fallbackMessage: 'Não foi possível salvar a categoria.',
  });

  return toCategory(category);
}

export async function updateCategory(id: number, data: CategoryRequest): Promise<Category> {
  const category = await request<CategoryResponse>(`/categorias/${id}`, {
    method: 'PUT',
    body: data,
    fallbackMessage: 'Não foi possível atualizar a categoria.',
  });

  return toCategory(category);
}

export function deleteCategory(id: number): Promise<void> {
  return request<void>(`/categorias/${id}`, {
    method: 'DELETE',
    fallbackMessage: 'Não foi possível excluir a categoria.',
  });
}
