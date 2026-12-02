export interface CategoryResponse {
  id: number;
  nome: string;
  descricao: string | null;
}

export interface Category {
  id: number;
  name: string;
  description: string | null;
}

export interface CategoryRequest {
  nome: string;
  descricao: string | null;
}

export function toCategory(response: CategoryResponse): Category {
  return {
    id: response.id,
    name: response.nome,
    description: response.descricao,
  };
}
