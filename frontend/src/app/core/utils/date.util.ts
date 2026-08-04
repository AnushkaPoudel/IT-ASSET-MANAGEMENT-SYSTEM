/**
 * Parses a backend "yyyy-MM-dd" date string into a local Date.
 * Avoids `new Date(isoString)`, which parses as UTC midnight and can
 * display as the previous day in timezones behind UTC.
 */
export function parseIsoDate(iso: string): Date {
  const [year, month, day] = iso.split('-').map(Number);
  return new Date(year, month - 1, day);
}

/**
 * Formats a local Date as a "yyyy-MM-dd" string for the backend.
 * Avoids `date.toISOString()`, which converts to UTC first and can
 * shift the date by a day depending on the local timezone offset.
 */
export function toIsoDate(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}
