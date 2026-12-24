import { Button } from "@/components/ui/button";
import { daysCount } from "@/utils/gridSelection";

const HINT = "Clique num dia ou use as setas. Com Shift você seleciona vários. Enter altera.";

type SelectionBarProps = { count: number; onChange: () => void; onClear: () => void };

export function SelectionBar({ count, onChange, onClear }: SelectionBarProps) {
  return (
    <div className="flex min-h-8 flex-wrap items-center gap-2 text-sm">
      <p aria-live="polite" className={count > 0 ? "font-medium" : "text-muted-foreground"}>
        {count > 0 ? `Seleção: ${daysCount(count)}` : HINT}
      </p>
      {count > 0 && (
        <>
          <Button type="button" size="sm" onClick={onChange}>Alterar</Button>
          <Button type="button" size="sm" variant="ghost" onClick={onClear}>Limpar seleção</Button>
        </>
      )}
    </div>
  );
}
