import { Button } from "@/components/ui/button";
import type { GridSelection } from "@/hooks/useGridSelection";
import { daysCount } from "@/utils/gridSelection";

const HINT = "Escolha um dia com um clique, um toque ou as setas. Enter altera.";
const EXTENDING_HINT = "Agora escolha o último dia.";

type SelectionBarProps = { count: number; selection: GridSelection };

export function SelectionBar({ count, selection }: SelectionBarProps) {
  return (
    <div className="flex min-h-8 flex-wrap items-center gap-2 text-sm">
      <p aria-live="polite" className={count > 0 ? "font-medium" : "text-muted-foreground"}>
        {count > 0 ? `Seleção: ${daysCount(count)}` : HINT}
      </p>
      {count > 0 && (
        <>
          <Button type="button" size="sm" onClick={selection.open}>Alterar</Button>
          <Button type="button" size="sm" variant={selection.isExtending ? "secondary" : "outline"}
            aria-pressed={selection.isExtending} onClick={selection.toggleExtending}>
            Selecionar vários
          </Button>
          <Button type="button" size="sm" variant="ghost" onClick={selection.clear}>Limpar seleção</Button>
          {selection.isExtending && <p className="text-muted-foreground">{EXTENDING_HINT}</p>}
        </>
      )}
    </div>
  );
}
