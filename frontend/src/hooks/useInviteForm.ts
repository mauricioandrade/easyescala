import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { toast } from "sonner";
import { z } from "zod";
import { errorMessage } from "@/utils/apiErrors";
import { emailSchema } from "@/utils/passwordRules";
import type { FormState } from "./formState";
import { useCreateInvitation } from "./useInvitations";

const inviteSchema = z.object({ name: z.string().trim().min(1, "Informe o nome."), email: emailSchema });

type InviteValues = z.infer<typeof inviteSchema>;

export function useInviteForm(onDone: () => void): FormState<InviteValues> & { reset: () => void } {
  const form = useForm<InviteValues>({ resolver: zodResolver(inviteSchema), defaultValues: { name: "", email: "" } });
  const create = useCreateInvitation();
  const onSubmit = form.handleSubmit((values) =>
    create.mutate({ ...values, role: "COMPANY_ADMIN" }, {
      onSuccess: (invitation) => {
        toast.success(`Convite enviado para ${invitation.email}.`);
        form.reset();
        onDone();
      },
    }),
  );
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: create.isPending,
    serverError: create.error ? errorMessage(create.error) : undefined,
    reset: () => {
      form.reset();
      create.reset();
    },
  };
}
