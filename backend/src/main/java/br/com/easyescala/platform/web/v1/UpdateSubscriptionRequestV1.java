package br.com.easyescala.platform.web.v1;

import br.com.easyescala.billing.SubscriptionChange;
import br.com.easyescala.billing.SubscriptionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UpdateSubscriptionRequestV1(@Size(max = 50) @Pattern(regexp = ".*\\S.*") String plan,
        @Positive Integer maxActiveEmployees, LocalDate trialEndsOn, SubscriptionStatus status,
        @NotBlank @Size(max = 500) String note) {

    SubscriptionChange toChange() {
        return new SubscriptionChange(plan == null ? null : plan.strip(), maxActiveEmployees, trialEndsOn, status);
    }
}
