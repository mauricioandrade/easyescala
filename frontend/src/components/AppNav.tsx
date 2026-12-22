import { NavLink } from "react-router";
import { cn } from "@/lib/utils";
import type { Session } from "@/types/session";
import { useNavItems } from "@/hooks/useNavItems";

type AppNavProps = {
  session: Session;
};

export function AppNav({ session }: AppNavProps) {
  const items = useNavItems(session);
  return (
    <nav aria-label="Principal">
      <ul className="flex flex-wrap gap-1 text-sm">
        {items.map((item) => (
          <li key={item.to}>
            <NavLink to={item.to} end
              className={({ isActive }) =>
                cn("rounded-md px-2 py-1 hover:bg-muted", isActive && "bg-muted font-medium")}>
              {item.label}
            </NavLink>
          </li>
        ))}
      </ul>
    </nav>
  );
}
