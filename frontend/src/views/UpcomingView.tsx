type UpcomingViewProps = {
  title: string;
};

export function UpcomingView({ title }: UpcomingViewProps) {
  return (
    <section className="grid gap-2">
      <h1 className="text-2xl font-semibold">{title}</h1>
      <p className="text-muted-foreground">Esta tela chega nas próximas etapas.</p>
    </section>
  );
}
