import type { UseFormRegisterReturn } from "react-hook-form";
import { PasswordField } from "./PasswordField";

type NewPasswordFieldsProps = {
  fields: { newPassword: UseFormRegisterReturn; confirmPassword: UseFormRegisterReturn };
  errors: { newPassword?: string; confirmPassword?: string };
};

export function NewPasswordFields({ fields, errors }: NewPasswordFieldsProps) {
  return (
    <>
      <PasswordField id="newPassword" label="Nova senha" autoComplete="new-password" showRules
        registration={fields.newPassword} error={errors.newPassword} />
      <PasswordField id="confirmPassword" label="Confirme a nova senha" autoComplete="new-password"
        registration={fields.confirmPassword} error={errors.confirmPassword} />
    </>
  );
}
