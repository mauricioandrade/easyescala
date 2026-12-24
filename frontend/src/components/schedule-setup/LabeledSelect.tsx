import { SELECT_CLASS, type SelectOption } from "@/components/SelectField";
import { Label } from "@/components/ui/label";
import { cn } from "@/lib/utils";

type LabeledSelectProps = {
  id: string;
  label: string;
  value: string;
  options: SelectOption[];
  onChange: (value: string) => void;
};

export function LabeledSelect({ id, label, value, options, onChange }: LabeledSelectProps) {
  return (
    <div className="grid min-w-0 gap-1.5">
      <Label htmlFor={id}>{label}</Label>
      <select id={id} value={value} onChange={(event) => onChange(event.target.value)}
        className={cn("w-full min-w-0", SELECT_CLASS)}>
        {options.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
      </select>
    </div>
  );
}
