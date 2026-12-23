import { ApiError } from "@/types/apiError";

const UNAUTHORIZED = 401;
const NOT_FOUND = 404;
const PRECONDITION_FAILED = 412;
const TOO_MANY_REQUESTS = 429;

export const GENERIC_ERROR = "Algo deu errado. Tente de novo em instantes.";
export const INVALID_CREDENTIALS = "E-mail ou senha incorretos.";
export const SUBSCRIPTION_SUSPENDED = "Assinatura suspensa. Fale com o suporte para voltar a fazer alterações.";
export const STALE_DATA = "Alguém alterou estes dados antes de você. Recarregue a tela e tente de novo.";
export const TOO_MANY_ATTEMPTS = "Muitas tentativas. Aguarde alguns minutos e tente de novo.";

export function isTooManyRequests(error: unknown): boolean {
  return error instanceof ApiError && error.status === TOO_MANY_REQUESTS;
}

export function loginErrorMessage(error: unknown): string {
  if (isTooManyRequests(error)) return TOO_MANY_ATTEMPTS;
  if (error instanceof ApiError && error.hasType("access-ended")) return error.message;
  if (error instanceof ApiError && error.status === UNAUTHORIZED) return INVALID_CREDENTIALS;
  return GENERIC_ERROR;
}

export function isStaleData(error: unknown): boolean {
  return error instanceof ApiError && error.status === PRECONDITION_FAILED;
}

export function errorMessage(error: unknown): string {
  if (isTooManyRequests(error)) return TOO_MANY_ATTEMPTS;
  if (isStaleData(error)) return STALE_DATA;
  if (error instanceof ApiError && error.hasType("subscription-suspended")) return SUBSCRIPTION_SUSPENDED;
  if (error instanceof ApiError && error.message) return error.message;
  return GENERIC_ERROR;
}

export function messageForType(error: unknown, type: string): string | undefined {
  return error instanceof ApiError && error.hasType(type) ? error.message : undefined;
}

export function isNotFound(error: unknown): boolean {
  return error instanceof ApiError && error.status === NOT_FOUND;
}
