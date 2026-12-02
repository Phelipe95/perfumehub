import { centsToNumber, moneyToCents, moneyToInput, parseMoneyInput } from './money';

describe('parseMoneyInput', () => {
  it.each([
    ['89,9', '89.90'],
    ['89.90', '89.90'],
    ['  150 ', '150.00'],
    ['0', '0.00'],
    ['007,5', '7.50'],
    ['99999999.99', '99999999.99'],
  ])('normaliza %j para %j', (input, expected) => {
    expect(parseMoneyInput(input)).toBe(expected);
  });

  it.each(['', 'abc', '-1', '1.234', '1,2,3', '123456789', '10.', '1e3'])('rejeita %j', (input) => {
    expect(parseMoneyInput(input)).toBeNull();
  });
});

describe('moneyToCents', () => {
  it('converte sem erro de ponto flutuante', () => {
    expect(moneyToCents('0.10') + moneyToCents('0.20')).toBe(30);
    expect(moneyToCents('89.90')).toBe(8990);
    expect(moneyToCents('150')).toBe(15000);
    expect(moneyToCents('1.5')).toBe(150);
  });
});

describe('conversões auxiliares', () => {
  it('converte centavos em número', () => {
    expect(centsToNumber(8990)).toBe(89.9);
  });

  it('formata número para o campo do formulário', () => {
    expect(moneyToInput(89.9)).toBe('89,90');
  });
});
