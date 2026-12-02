/** Data local no formato aceito por `<input type="date">` (AAAA-MM-DD). */
export function getTodayDate(today: Date = new Date()): string {
  const year = today.getFullYear();
  const month = String(today.getMonth() + 1).padStart(2, '0');
  const day = String(today.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
}

export function isFutureDate(date: string, today: string = getTodayDate()): boolean {
  // O formato AAAA-MM-DD permite comparar como texto.
  return date > today;
}
