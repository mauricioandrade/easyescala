import type { ReactNode } from "react";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogTitle } from "@/components/ui/dialog";

type FormDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  trigger: { label: string; ariaLabel?: string; variant: "default" | "outline" };
  heading: { title: string; description: string };
  children: ReactNode;
};

export function FormDialog({ open, onOpenChange, trigger, heading, children }: FormDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <Button variant={trigger.variant} size={trigger.variant === "outline" ? "sm" : "default"}
        aria-label={trigger.ariaLabel} onClick={() => onOpenChange(true)}>
        {trigger.label}
      </Button>
      <DialogContent>
        <DialogTitle>{heading.title}</DialogTitle>
        <DialogDescription>{heading.description}</DialogDescription>
        {children}
      </DialogContent>
    </Dialog>
  );
}
