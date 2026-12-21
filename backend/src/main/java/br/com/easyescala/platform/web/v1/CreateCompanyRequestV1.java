package br.com.easyescala.platform.web.v1;

import br.com.easyescala.billing.SubscriptionService.TrialRequest;
import br.com.easyescala.company.NewCompany;
import br.com.easyescala.platform.service.CompanyOnboarding;
import br.com.easyescala.platform.service.CompanyOnboarding.FirstAdmin;
import br.com.easyescala.shared.cnpj.ValidCnpj;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequestV1(@NotBlank @ValidCnpj String cnpj, @NotBlank @Size(max = 150) String legalName,
        @Size(max = 150) String tradeName, @NotBlank @Pattern(regexp = "[A-Za-z]{2}") String state,
        @NotBlank @Size(max = 120) String city, @NotBlank @Size(max = 50) String plan,
        @NotNull @Positive Integer maxActiveEmployees, @Positive Integer trialDays,
        @NotNull @Valid FirstAdminRequestV1 admin) {

    static final int DEFAULT_TRIAL_DAYS = 30;

    CompanyOnboarding toOnboarding() {
        var company = new NewCompany(cnpj, legalName, tradeName, state, city);
        var days = trialDays == null ? DEFAULT_TRIAL_DAYS : trialDays;
        var trial = new TrialRequest(plan.strip(), maxActiveEmployees, days);
        return new CompanyOnboarding(company, trial, new FirstAdmin(admin.name(), admin.email()));
    }

    public record FirstAdminRequestV1(@NotBlank @Size(max = 150) String name,
            @NotBlank @Email @Size(max = 254) String email) {
    }
}
