import { getJson, postJson, putJson, deleteResource } from './api';

export function createProduct(productData) {
    return postJson(
        '/api/produtos',
        productData,
        'Não foi possível cadastrar o produto.',
    );
}

export function getProducts(signal) {
    return getJson(
        '/api/produtos',
        signal,
        'Não foi possível carregar os produtos.',
    );
}

export function updateProduct(productId, productData) {
    return putJson(
        `/api/produtos/${productId}`,
        productData,
        'Não foi possível atualizar o produto.',
    );
}

export function deleteProduct(productId) {
    return deleteResource(
        `/api/produtos/${productId}`,
        'Não foi possível excluir o produto.',
    );
}