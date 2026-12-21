import { Button } from "@/components/ui/button";
import { useMarkNotificationRead } from "@/hooks/useNotifications";
import type { AppNotification } from "@/types/admin";
import { formatDateTime } from "@/utils/formatDate";

type NotificationListProps = {
  id: string;
  notifications: AppNotification[];
};

export function NotificationList({ id, notifications }: NotificationListProps) {
  const markRead = useMarkNotificationRead();
  return (
    <section id={id} aria-label="Avisos não lidos"
      className="absolute right-0 z-20 mt-2 grid w-80 gap-2 rounded-lg border bg-popover p-3 shadow-md">
      {notifications.length === 0 && <p className="text-sm text-muted-foreground">Nenhum aviso novo.</p>}
      <ul className="grid gap-2">
        {notifications.map((notification) => (
          <li key={notification.id} className="grid gap-1 rounded-md border p-2 text-sm">
            <p className="font-medium">{notification.title}</p>
            <p className="text-muted-foreground">{notification.body}</p>
            <p className="text-xs text-muted-foreground">{formatDateTime(notification.createdAt)}</p>
            <Button variant="link" size="sm" className="w-fit px-0" disabled={markRead.isPending}
              onClick={() => markRead.mutate(notification.id)}>
              Marcar como lido
            </Button>
          </li>
        ))}
      </ul>
    </section>
  );
}
