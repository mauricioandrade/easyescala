import { z } from "zod";
import { emailSchema } from "./passwordRules";

const departmentIdsSchema = z.array(z.string()).min(1, "Escolha pelo menos um setor.");

export const managerInviteSchema = z.object({
  name: z.string().trim().min(1, "Informe o nome."),
  email: emailSchema,
  departmentIds: departmentIdsSchema,
});

export const managerDepartmentsSchema = z.object({ departmentIds: departmentIdsSchema });

export type ManagerInviteValues = z.infer<typeof managerInviteSchema>;
export type ManagerDepartmentsValues = z.infer<typeof managerDepartmentsSchema>;

export const MANAGER_INVITE_FIELDS = ["name", "email", "departmentIds"] as const;
