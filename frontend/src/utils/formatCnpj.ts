const CNPJ_LENGTH = 14;
const NON_CNPJ_CHARACTERS = /[^0-9A-Z]/g;
const MASK_BREAKS: Record<number, string> = { 2: ".", 5: ".", 8: "/", 12: "-" };

export const CNPJ_FORMAT = /^[0-9A-Z]{12}[0-9]{2}$/;

export function normalizeCnpj(value: string): string {
  return value.toUpperCase().replace(NON_CNPJ_CHARACTERS, "").slice(0, CNPJ_LENGTH);
}

export function formatCnpj(value: string): string {
  return [...normalizeCnpj(value)]
    .map((character, index) => `${index > 0 ? (MASK_BREAKS[index] ?? "") : ""}${character}`)
    .join("");
}
