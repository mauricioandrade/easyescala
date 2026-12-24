package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.service.HolidayService;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/holidays")
class HolidayControllerV1 {

    private static final int MIN_YEAR = 2000;
    private static final int MAX_YEAR = 2100;

    private final HolidayService holidayService;

    HolidayControllerV1(HolidayService holidayService) {
        this.holidayService = holidayService;
    }

    @GetMapping
    List<HolidayV1> list(@RequestParam UUID establishmentId, @RequestParam @Min(MIN_YEAR) @Max(MAX_YEAR) int year) {
        return holidayService.list(scope().requireCompanyId(), establishmentId, Year.of(year)).stream()
                .map(HolidayV1::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    HolidayV1 create(@Valid @RequestBody HolidayRequestV1 body) {
        var scope = scope();
        return HolidayV1.from(holidayService.create(scope.requireCompanyId(), body.toNewHoliday(), scope.userId()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        holidayService.delete(scope().requireCompanyId(), id);
    }

    private static AccessScope scope() {
        return TenantContext.scope().orElseThrow();
    }
}
