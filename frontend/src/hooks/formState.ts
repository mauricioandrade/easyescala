import type { BaseSyntheticEvent } from "react";
import type { FieldErrors, FieldValues, UseFormRegister } from "react-hook-form";

export type FormState<T extends FieldValues> = {
  register: UseFormRegister<T>;
  errors: FieldErrors<T>;
  onSubmit: (event?: BaseSyntheticEvent) => Promise<void>;
  isPending: boolean;
  serverError?: string;
};
