import { postJson } from './api';

export function createPurchase(purchaseData) {
    return postJson(
        '/api/entradas-estoque/lote',
        purchaseData,
        'Não foi possível registrar a compra.',
    );
}