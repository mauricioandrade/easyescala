import { randomInt, randomUUID } from "node:crypto";

const CNPJ_WEIGHTS_FIRST = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
const CNPJ_WEIGHTS_SECOND = [6, ...CNPJ_WEIGHTS_FIRST];
const CNPJ_BASE_LENGTH = 12;
const MODULUS = 11;
const MIN_REMAINDER_FOR_DIGIT = 2;

function checkDigit(digits: number[], weights: number[]): number {
  const remainder = digits.reduce((sum, digit, index) => sum + digit * (weights[index] ?? 0), 0) % MODULUS;
  return remainder < MIN_REMAINDER_FOR_DIGIT ? 0 : MODULUS - remainder;
}

export function uniqueCnpj(): string {
  const base = Array.from({ length: CNPJ_BASE_LENGTH }, () => randomInt(10));
  const first = checkDigit(base, CNPJ_WEIGHTS_FIRST);
  const second = checkDigit([...base, first], CNPJ_WEIGHTS_SECOND);
  return [...base, first, second].join("");
}

export function uniqueEmail(prefix: string): string {
  return `${prefix}-${randomUUID().slice(0, 8)}@e2e.easyescala.local`;
}

export const STRONG_PASSWORD = "Escala-forte-2026-e2e";

const CPF_BASE_LENGTH = 9;
const CPF_FIRST_WEIGHT = 10;

function cpfDigit(digits: number[]): number {
  const firstWeight = CPF_FIRST_WEIGHT + digits.length - CPF_BASE_LENGTH;
  const sum = digits.reduce((total, digit, index) => total + digit * (firstWeight - index), 0);
  const remainder = (sum * CPF_FIRST_WEIGHT) % MODULUS;
  return remainder === CPF_FIRST_WEIGHT ? 0 : remainder;
}

export function uniqueCpf(): string {
  const base = Array.from({ length: CPF_BASE_LENGTH }, () => randomInt(10));
  const first = cpfDigit(base);
  return [...base, first, cpfDigit([...base, first])].join("");
}
