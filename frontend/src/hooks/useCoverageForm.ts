import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import type { Versioned } from "@/services/apiClient";
import type { CoverageRequirement, Shift } from "@/types/schedule";
import { errorMessage } from "@/utils/apiErrors";
import { coverageDefaults, coverageSchema, type CoverageValues, toCoverage } from "@/utils/coverageRules";
import type { FormState } from "./formState";
import { useSaveCoverage } from "./useCoverage";

export type CoverageSource = {
  departmentId: string;
  shifts: Shift[];
  coverage: Versioned<CoverageRequirement[]>;
};

export function useCoverageForm({ departmentId, shifts, coverage }: CoverageSource): FormState<CoverageValues> {
  const form = useForm<CoverageValues>({
    resolver: zodResolver(coverageSchema), defaultValues: coverageDefaults(shifts, coverage.data),
  });
  const save = useSaveCoverage(departmentId);
  const onSubmit = form.handleSubmit((values) => save.mutate(
    { requirements: toCoverage(values), etag: coverage.etag ?? "" },
    { onSuccess: () => toast.success("Cobertura mínima salva.") },
  ));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: save.isPending,
    serverError: save.error ? errorMessage(save.error) : undefined,
  };
}
