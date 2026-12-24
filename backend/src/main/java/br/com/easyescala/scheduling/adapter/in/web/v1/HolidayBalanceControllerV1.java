package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.application.port.in.HolidayBalanceUseCase;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employees/{employeeId}/holiday-balance")
class HolidayBalanceControllerV1 {

    private final HolidayBalanceUseCase balances;

    HolidayBalanceControllerV1(HolidayBalanceUseCase balances) {
        this.balances = balances;
    }

    @GetMapping
    HolidayBalanceV1 find(@PathVariable UUID employeeId) {
        return HolidayBalanceV1.from(balances.find(scope(), employeeId));
    }

    @PutMapping("/opening")
    HolidayBalanceV1 setOpening(@PathVariable UUID employeeId, @Valid @RequestBody HolidayOpeningV1 body) {
        return HolidayBalanceV1.from(balances.setOpening(scope(), employeeId, body.toNewOpening()));
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
