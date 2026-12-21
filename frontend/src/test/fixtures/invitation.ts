import type { InvitationPreview } from "@/types/invitation";

export function invitationPreview(overrides: Partial<InvitationPreview> = {}): InvitationPreview {
  return {
    companyName: "Posto Itobi",
    inviteeName: "Ana Lima",
    existingAccount: false,
    termsVersion: "2026-12",
    privacyVersion: "2026-12",
    ...overrides,
  };
}
