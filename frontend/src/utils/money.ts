/**
 * Valores monetários são mantidos como texto normalizado ("1234.50") e as
 * contas são feitas em centavos inteiros, evitando erros de ponto flutuante.
 */

export const MAX_MONEY = '99999999.99';

const MONEY_PATTERN = /^(\d{1,8})(?:[.,](\d{1,2}))?$/;

/**
 * Valida e normaliza um valor digitado. Aceita vírgula ou ponto e até duas
 * casas decimais. Retorna `null` se o valor for inválido.
 *
 * @example parseMoneyInput('89,9') // '89.90'
 */
export function parseMoneyInput(value: string): string | null {
  const match = MONEY_PATTERN.exec(value.trim());

  if (!match) {
    return null;
  }

  const [, integerPart, decimalPart = ''] = match;

  return `${Number(integerPart)}.${decimalPart.padEnd(2, '0')}`;
}

export function moneyToCents(value: string): number {
  const [integerPart, decimalPart = '0'] = value.split('.');

  return Number(integerPart) * 100 + Number(decimalPart.padEnd(2, '0').slice(0, 2));
}

export function centsToNumber(cents: number): number {
  return cents / 100;
}

/** Valor numérico vindo da API → texto para preencher um campo de formulário. */
export function moneyToInput(value: number): string {
  return value.toFixed(2).replace('.', ',');
}
