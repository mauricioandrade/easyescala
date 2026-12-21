import { useState } from "react";
import type { UseFormRegisterReturn } from "react-hook-form";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { PASSWORD_RULES_TEXT } from "@/utils/passwordRules";
import { FieldMessage } from "./FieldMessage";
import { PasswordVisibilityToggle } from "./PasswordVisibilityToggle";

type PasswordFieldProps = {
  id: string;
  label: string;
  registration: UseFormRegisterReturn;
  autoComplete: "current-password" | "new-password";
  error?: string;
  showRules?: boolean;
};

export function PasswordField({ id, label, registration, autoComplete, error, showRules = false }: PasswordFieldProps) {
  const { name, onChange, onBlur, ref } = registration;
  const [isVisible, setIsVisible] = useState(false);
  const describedBy = [showRules ? `${id}-rules` : "", error ? `${id}-error` : ""].filter(Boolean).join(" ");
  return (
    <div className="grid gap-1.5">
      <Label htmlFor={id}>{label}</Label>
      <div className="flex gap-1">
        <Input id={id} type={isVisible ? "text" : "password"} autoComplete={autoComplete}
          aria-invalid={error ? true : undefined} aria-describedby={describedBy || undefined}
          name={name} onChange={onChange}
          onBlur={onBlur} ref={ref} />
        <PasswordVisibilityToggle isVisible={isVisible} onToggle={() => setIsVisible((visible) => !visible)} />
      </div>
      {showRules && (
        <p id={`${id}-rules`} className="text-sm text-muted-foreground">{PASSWORD_RULES_TEXT}</p>
      )}
      <FieldMessage id={`${id}-error`} message={error} />
    </div>
  );
}
