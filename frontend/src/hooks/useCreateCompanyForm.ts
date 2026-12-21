import { zodResolver } from "@hookform/resolvers/zod";
import type { UseFormRegisterReturn } from "react-hook-form";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import type { CreateCompanyRequest } from "@/services/platformCompanyService";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { COMPANY_DEFAULTS, COMPANY_FIELDS, companySchema, type CompanyValues } from "@/utils/companyRules";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { formatCnpj, normalizeCnpj } from "@/utils/formatCnpj";
import { applyServerFieldErrors } from "@/utils/formErrors";
import { platformCompanyPath } from "@/utils/sessionRoutes";
import type { FormState } from "./formState";
import { useCreateCompany } from "./useCreateCompany";

const CNPJ_RULES = [
  { type: "cnpj-already-registered", field: "cnpj" },
  { type: "invalid-cnpj", field: "cnpj" },
] as const;

function toRequest(values: CompanyValues): CreateCompanyRequest {
  const tradeName = values.tradeName || undefined;
  return { ...values, cnpj: normalizeCnpj(values.cnpj), state: values.state.toUpperCase(), tradeName };
}

function isFieldProblem(error: Error): boolean {
  return CNPJ_RULES.some((rule) => messageForType(error, rule.type)) || hasValidationErrors(error, COMPANY_FIELDS);
}

type CreateCompanyForm = FormState<CompanyValues> & { cnpjRegistration: UseFormRegisterReturn };

export function useCreateCompanyForm(): CreateCompanyForm {
  const form = useForm<CompanyValues>({ resolver: zodResolver(companySchema), defaultValues: COMPANY_DEFAULTS });
  const create = useCreateCompany();
  const navigate = useNavigate();
  const onSubmit = form.handleSubmit((values) => create.mutate(toRequest(values), {
    onSuccess: (company) => {
      toast.success(`Empresa cadastrada. Convite enviado para ${values.admin.email}.`);
      void navigate(platformCompanyPath(company.id));
    },
    onError: (error) => {
      if (!applyServerFieldErrors(error, form.setError, [...CNPJ_RULES])) {
        applyValidationErrors(error, form.setError, COMPANY_FIELDS);
      }
    },
  }));
  const cnpjRegistration = form.register("cnpj", {
    onChange: (event: { target: { value: string } }) => form.setValue("cnpj", formatCnpj(event.target.value)),
  });
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: create.isPending,
    serverError: create.error && !isFieldProblem(create.error) ? errorMessage(create.error) : undefined,
    cnpjRegistration,
  };
}
