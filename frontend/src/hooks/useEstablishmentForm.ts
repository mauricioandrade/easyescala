import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import type { Establishment } from "@/types/structure";
import { ESTABLISHMENT_FIELDS, establishmentSchema, type EstablishmentValues } from "@/utils/structureRules";
import type { FormState } from "./formState";
import { showStructureErrors, structureServerError } from "./structureFormErrors";
import { useSaveEstablishment } from "./useEstablishments";

const ERRORS = { nameTakenType: "establishment-name-taken", fields: ESTABLISHMENT_FIELDS };

function defaultsOf(establishment?: Establishment): EstablishmentValues {
  return { name: establishment?.name ?? "", state: establishment?.state ?? "", city: establishment?.city ?? "" };
}

export function useEstablishmentForm(
  establishment: Establishment | undefined,
  onDone: () => void,
): FormState<EstablishmentValues> & { reset: () => void } {
  const form = useForm<EstablishmentValues>({
    resolver: zodResolver(establishmentSchema), defaultValues: defaultsOf(establishment),
  });
  const save = useSaveEstablishment();
  const onSubmit = form.handleSubmit((values) => save.mutate(
    { id: establishment?.id, input: { ...values, state: values.state.toUpperCase() } },
    {
      onSuccess: (saved) => {
        toast.success(establishment ? `${saved.name} foi atualizada.` : `${saved.name} foi criada.`);
        onDone();
      },
      onError: (error) => showStructureErrors(error, form.setError, ERRORS),
    },
  ));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: save.isPending,
    serverError: structureServerError(save.error, ERRORS),
    reset: () => {
      form.reset(defaultsOf(establishment));
      save.reset();
    },
  };
}
