import type { UseFormRegisterReturn } from "react-hook-form";
import { Link } from "react-router";
import { ROUTES } from "@/utils/sessionRoutes";
import { FieldMessage } from "./FieldMessage";

type TermsCheckboxProps = {
  registration: UseFormRegisterReturn;
  versions: { terms: string; privacy: string };
  error?: string;
};

const LINK_CLASS = "font-medium text-primary underline underline-offset-4";

export function TermsCheckbox({ registration, versions, error }: TermsCheckboxProps) {
  const { name, onChange, onBlur, ref } = registration;
  return (
    <div className="grid gap-1.5">
      <div className="flex items-start gap-2 text-sm">
        <input id="acceptTerms" type="checkbox" className="mt-0.5 size-4 accent-primary" name={name} onChange={onChange}
          onBlur={onBlur} ref={ref} aria-invalid={error ? true : undefined}
          aria-describedby={error ? "acceptTerms-error" : undefined} />
        <label htmlFor="acceptTerms">Li e aceito os termos de uso e a política de privacidade.</label>
      </div>
      <p className="text-sm text-muted-foreground">
        Leia os{" "}
        <Link to={`${ROUTES.terms}?versao=${versions.terms}`} target="_blank" className={LINK_CLASS}>
          termos de uso
        </Link>{" "}
        e a{" "}
        <Link to={`${ROUTES.privacy}?versao=${versions.privacy}`} target="_blank" className={LINK_CLASS}>
          política de privacidade
        </Link>{" "}
        (abrem em outra aba).
      </p>
      <FieldMessage id="acceptTerms-error" message={error} />
    </div>
  );
}
