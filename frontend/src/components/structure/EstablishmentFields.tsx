import type { FieldErrors, UseFormRegister } from "react-hook-form";
import type { EstablishmentValues } from "@/utils/structureRules";
import { TextField } from "../TextField";

type EstablishmentFieldsProps = {
  id: string;
  register: UseFormRegister<EstablishmentValues>;
  errors: FieldErrors<EstablishmentValues>;
};

export function EstablishmentFields({ id, register, errors }: EstablishmentFieldsProps) {
  return (
    <>
      <TextField id={`${id}-name`} label="Nome" registration={register("name")} error={errors.name?.message} />
      <TextField id={`${id}-state`} label="UF" registration={register("state")} error={errors.state?.message} />
      <TextField id={`${id}-city`} label="Município" registration={register("city")} error={errors.city?.message} />
    </>
  );
}
