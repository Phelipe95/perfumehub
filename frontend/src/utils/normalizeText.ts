/**
 * Prepara um texto para busca: ignora acentos, maiúsculas e espaços nas
 * extremidades ("  Âmbar " → "ambar").
 */
export function normalizeText(text: string): string {
  return text
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLocaleLowerCase('pt-BR')
    .trim();
}

export function includesNormalized(text: string, search: string): boolean {
  return normalizeText(text).includes(normalizeText(search));
}
