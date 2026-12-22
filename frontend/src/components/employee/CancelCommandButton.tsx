import { Button } from "@/components/ui/button";
import type { EmployeeCancel } from "@/hooks/useEmployeeCancel";
import { ConfirmDialog } from "../ConfirmDialog";

type CancelCommandButtonProps = {
  label: string;
  content: { title: string; description: string; confirmLabel: string };
  cancel: EmployeeCancel;
};

export function CancelCommandButton({ label, content, cancel }: CancelCommandButtonProps) {
  return (
    <>
      <Button variant="outline" size="sm" onClick={cancel.open}>{label}</Button>
      <ConfirmDialog open={cancel.isOpen} content={content} isPending={cancel.isPending} onConfirm={cancel.confirm}
        onClose={cancel.close} />
    </>
  );
}
