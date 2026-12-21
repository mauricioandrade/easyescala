import { Button } from "@/components/ui/button";

type SubmitButtonProps = {
  label: string;
  pendingLabel: string;
  isPending: boolean;
};

export function SubmitButton({ label, pendingLabel, isPending }: SubmitButtonProps) {
  return (
    <Button type="submit" size="lg" disabled={isPending} className="w-full">
      {isPending ? pendingLabel : label}
    </Button>
  );
}
