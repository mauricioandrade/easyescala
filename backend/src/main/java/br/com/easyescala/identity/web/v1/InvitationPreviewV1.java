package br.com.easyescala.identity.web.v1;

public record InvitationPreviewV1(String companyName, String inviteeName, boolean existingAccount,
        String termsVersion, String privacyVersion) {
}
