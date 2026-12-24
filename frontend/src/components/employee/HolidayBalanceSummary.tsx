import type { HolidayBalance } from "@/types/employeeSchedule";
import { formatDate } from "@/utils/formatDate";
import { balanceLabel, latestEntries } from "@/utils/holidayBalanceRules";

const SHOWN_ENTRIES = 5;
const ENTRY_LABELS = { HOLIDAY_WORKED: "trabalhou no feriado (+1)", DAY_OFF: "folga de feriado (−1)" };

export function HolidayBalanceSummary({ balance }: { balance: HolidayBalance }) {
  const { opening } = balance;
  return (
    <div className="grid gap-2 text-sm">
      <p className="font-medium">{balanceLabel(balance.balance)}</p>
      <p className="text-muted-foreground">Feriados trabalhados no ano: {balance.workedInYear}</p>
      <ul aria-label="Histórico de feriados" className="grid gap-1">
        {latestEntries(balance, SHOWN_ENTRIES).map(({ date, type }) => (
          <li key={`${date}-${type}`}>{formatDate(date)}: {ENTRY_LABELS[type]}</li>
        ))}
        {opening && (
          <li>
            Saldo inicial em {formatDate(opening.asOf)}: {balanceLabel(opening.owedDays).toLowerCase()}
            {opening.note && <span className="text-muted-foreground break-words"> ({opening.note})</span>}
          </li>
        )}
      </ul>
    </div>
  );
}
