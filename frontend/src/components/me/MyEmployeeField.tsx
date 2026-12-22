type MyEmployeeFieldProps = {
  label: string;
  value?: string | null;
};

export function MyEmployeeField({ label, value }: MyEmployeeFieldProps) {
  return (
    <div className="grid gap-0.5">
      <dt className="text-sm text-muted-foreground">{label}</dt>
      <dd className="font-medium">{value ?? "—"}</dd>
    </div>
  );
}
