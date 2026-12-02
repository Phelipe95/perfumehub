import { includesNormalized, normalizeText } from './normalizeText';

describe('normalizeText', () => {
  it('remove acentos, espaços nas pontas e maiúsculas', () => {
    expect(normalizeText('  Âmbar Ção ')).toBe('ambar cao');
  });
});

describe('includesNormalized', () => {
  it('encontra o termo ignorando acentos e caixa', () => {
    expect(includesNormalized('Perfume Âmbar Noir', 'ambar')).toBe(true);
    expect(includesNormalized('Perfume Ambar Noir', 'ÂMBAR')).toBe(true);
  });

  it('busca vazia encontra tudo', () => {
    expect(includesNormalized('Qualquer', '   ')).toBe(true);
  });

  it('não encontra termos ausentes', () => {
    expect(includesNormalized('Floral', 'cítrico')).toBe(false);
  });
});
