import { useState } from "react";
import { Bell } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useUnreadNotifications } from "@/hooks/useNotifications";
import { NotificationList } from "./NotificationList";

const COUNTER_CLASS = "absolute -top-1 -right-1 rounded-full bg-red-600 px-1.5 text-xs text-white";

export function NotificationBell() {
  const [isOpen, setIsOpen] = useState(false);
  const { data } = useUnreadNotifications();
  const unread = data?.totalElements ?? 0;
  return (
    <div className="relative">
      <Button variant="ghost" size="icon" aria-expanded={isOpen} aria-controls="notification-panel"
        aria-label={`Avisos: ${unread} não lidos`} onClick={() => setIsOpen((open) => !open)}>
        <Bell aria-hidden="true" />
        {unread > 0 && (
          <span aria-hidden="true" className={COUNTER_CLASS}>
            {unread}
          </span>
        )}
      </Button>
      {isOpen && <NotificationList id="notification-panel" notifications={data?.content ?? []} />}
    </div>
  );
}
