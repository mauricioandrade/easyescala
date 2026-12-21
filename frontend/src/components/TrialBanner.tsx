import { cn } from "@/lib/utils";
import { useSubscription } from "@/hooks/useSubscription";
import { bannerMessage } from "@/utils/trialMessage";

type TrialBannerProps = {
  isCompanyAdmin: boolean;
};

export function TrialBanner({ isCompanyAdmin }: TrialBannerProps) {
  const { data: subscription } = useSubscription(isCompanyAdmin);
  const message = subscription ? bannerMessage(subscription) : null;
  if (!message) return null;
  return (
    <div role={message.tone === "danger" ? "alert" : "status"}
      className={cn("px-4 py-2 text-center text-sm font-medium",
        message.tone === "danger" ? "bg-red-100 text-red-900" : "bg-amber-100 text-amber-900")}>
      {message.text}
    </div>
  );
}
