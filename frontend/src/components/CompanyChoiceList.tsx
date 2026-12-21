import { Button } from "@/components/ui/button";
import type { Membership } from "@/types/session";
import { ROLE_LABELS } from "@/utils/roles";

type CompanyChoiceListProps = {
  memberships: Membership[];
  isPending: boolean;
  onChoose: (companyId: string) => void;
};

export function CompanyChoiceList({ memberships, isPending, onChoose }: CompanyChoiceListProps) {
  return (
    <ul className="grid gap-2">
      {memberships.map((membership) => (
        <li key={membership.companyId}>
          <Button variant="outline" size="lg" disabled={isPending} className="h-auto w-full justify-between py-2"
            onClick={() => onChoose(membership.companyId)}>
            <span className="font-medium">{membership.companyName}</span>
            <span className="text-muted-foreground">{ROLE_LABELS[membership.role]}</span>
          </Button>
        </li>
      ))}
    </ul>
  );
}
