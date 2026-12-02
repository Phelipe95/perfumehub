/** Produto como retornado pela API (`ProdutoRespostaDTO`). */
export interface ProductResponse {
  id: number;
  nome: string;
  preco: number;
  quantidadeEstoque: number;
  categoriaId: number;
  categoriaNome: string;
  custoMedio: number | null;
  margem: number | null;
  ativo: boolean;
  possuiCompras: boolean;
  versao: number;
}

/** Produto no formato usado pela interface. */
export interface Product {
  id: number;
  name: string;
  price: number;
  quantity: number;
  categoryId: number;
  categoryName: string;
  averageCost: number | null;
  margin: number | null;
  active: boolean;
  hasPurchases: boolean;
  version: number;
}

/** Valores monetários trafegam como texto ("150.00") para não perder precisão. */
export interface InitialPurchaseRequest {
  dataCompra: string;
  quantidade: number;
  custoUnitario: string;
}

export interface ProductCreateRequest {
  nome: string;
  preco: string;
  categoriaId: number;
  compraInicial: InitialPurchaseRequest | null;
}

export interface ProductUpdateRequest {
  nome: string;
  preco: string;
  categoriaId: number;
  versao: number;
}

export function toProduct(response: ProductResponse): Product {
  return {
    id: response.id,
    name: response.nome,
    price: response.preco,
    quantity: response.quantidadeEstoque,
    categoryId: response.categoriaId,
    categoryName: response.categoriaNome,
    averageCost: response.custoMedio,
    margin: response.margem,
    active: response.ativo,
    hasPurchases: response.possuiCompras,
    version: response.versao,
  };
}
