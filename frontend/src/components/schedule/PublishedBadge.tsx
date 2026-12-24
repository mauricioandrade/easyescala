import { Lock, PencilLine } from "lucide-react";
import { Badge } from "@/components/ui/badge";

export function PublishedBadge({ isPublished }: { isPublished: boolean }) {
  if (!isPublished) return <Badge variant="outline"><PencilLine aria-hidden="true" />Rascunho</Badge>;
  return <Badge><Lock aria-hidden="true" />Publicada</Badge>;
}
