import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate } from "react-router";
import type { AcceptInvitationRequest } from "@/services/invitationService";
import type { InvitationPreview } from "@/types/invitation";
import { errorMessage } from "@/utils/apiErrors";
import { applyServerFieldErrors, type ServerFieldRule } from "@/utils/formErrors";
import {
  type AcceptInvitationValues, existingAccountSchema, INVITATION_FIELD_ERRORS, newAccountSchema,
} from "@/utils/invitationRules";
import { invitationOutcome, type InvitationOutcome } from "@/utils/invitationOutcome";
import { homePathFor } from "@/utils/sessionRoutes";
import type { FormState } from "./formState";
import { useAcceptInvitation } from "./useAcceptInvitation";

const EMPTY: AcceptInvitationValues = { newPassword: "", confirmPassword: "", acceptTerms: false };
const FIELD_RULES: ServerFieldRule<AcceptInvitationValues>[] = [...INVITATION_FIELD_ERRORS];

function toRequest(values: AcceptInvitationValues, preview: InvitationPreview): AcceptInvitationRequest {
  return {
    password: preview.existingAccount ? undefined : values.newPassword,
    acceptTerms: values.acceptTerms,
    termsVersion: preview.termsVersion,
    privacyVersion: preview.privacyVersion,
  };
}

type AcceptFormState = FormState<AcceptInvitationValues> & { outcome: InvitationOutcome };

export function useAcceptInvitationForm(token: string, preview: InvitationPreview): AcceptFormState {
  const schema = preview.existingAccount ? existingAccountSchema : newAccountSchema;
  const form = useForm<AcceptInvitationValues>({ resolver: zodResolver(schema), defaultValues: EMPTY });
  const accept = useAcceptInvitation(token);
  const navigate = useNavigate();
  const onSubmit = form.handleSubmit((values) =>
    accept.mutate(toRequest(values, preview), {
      onSuccess: (session) => void navigate(homePathFor(session), { replace: true }),
      onError: (error) => applyServerFieldErrors(error, form.setError, FIELD_RULES),
    }),
  );
  const outcome = invitationOutcome(accept.error);
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: accept.isPending,
    outcome,
    serverError: outcome === "failed" ? errorMessage(accept.error) : undefined,
  };
}
