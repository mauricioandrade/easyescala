import { zodResolver } from "@hookform/resolvers/zod";
import { useQueryClient } from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { ApiError } from "@/types/apiError";
import type { VersionedCompany } from "@/types/platform";
import { errorMessage } from "@/utils/apiErrors";
import {
  STALE_DATA, subscriptionDefaults, subscriptionSchema, type SubscriptionValues,
} from "@/utils/subscriptionRules";
import type { FormState } from "./formState";
import { platformCompanyKey } from "./usePlatformCompany";
import { useUpdateSubscription } from "./useUpdateSubscription";

const PRECONDITION_FAILED = 412;

function submitError(error: Error | null, isStale: boolean): string | undefined {
  if (!error) return undefined;
  return isStale ? STALE_DATA : errorMessage(error);
}

type SubscriptionForm = FormState<SubscriptionValues> & { isStale: boolean; reload: () => void };

export function useSubscriptionForm(id: string, { company, etag }: VersionedCompany): SubscriptionForm {
  const form = useForm<SubscriptionValues>({
    resolver: zodResolver(subscriptionSchema),
    defaultValues: subscriptionDefaults(company),
  });
  const update = useUpdateSubscription(id);
  const queryClient = useQueryClient();
  const onSubmit = form.handleSubmit(({ trialEndsOn, ...values }) => update.mutate(
    { etag: etag ?? "", body: { ...values, trialEndsOn: trialEndsOn || undefined } },
    { onSuccess: () => toast.success("Assinatura atualizada.") },
  ));
  const isStale = update.error instanceof ApiError && update.error.status === PRECONDITION_FAILED;
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: update.isPending,
    serverError: submitError(update.error, isStale),
    isStale,
    reload: () => void queryClient.invalidateQueries({ queryKey: platformCompanyKey(id) }),
  };
}
