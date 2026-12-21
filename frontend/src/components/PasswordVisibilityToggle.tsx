import { Eye, EyeOff } from "lucide-react";
import { Button } from "@/components/ui/button";

type PasswordVisibilityToggleProps = {
  isVisible: boolean;
  onToggle: () => void;
};

export function PasswordVisibilityToggle({ isVisible, onToggle }: PasswordVisibilityToggleProps) {
  return (
    <Button type="button" variant="outline" size="icon" aria-label="Mostrar senha" aria-pressed={isVisible}
      onClick={onToggle}>
      {isVisible ? <EyeOff aria-hidden="true" /> : <Eye aria-hidden="true" />}
    </Button>
  );
}
