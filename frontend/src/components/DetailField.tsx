type DetailFieldProps = {
  label: string;
  value?: string | null;
};

export function DetailField({ label, value }: DetailFieldProps) {
  return (
    <div className="grid gap-0.5">
      <dt className="text-sm text-muted-foreground">{label}</dt>
      <dd className="font-medium break-words">{value ?? "—"}</dd>
    </div>
  );
}
