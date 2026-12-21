package br.com.easyescala.platform.web.v1;

import br.com.easyescala.billing.SubscriptionStatus;
import br.com.easyescala.platform.service.CompanyOnboardingService;
import br.com.easyescala.platform.service.PlatformCompanyFilter;
import br.com.easyescala.platform.service.PlatformCompanyQueryService;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.shared.web.PageResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(PlatformCompanyControllerV1.BASE_PATH)
class PlatformCompanyControllerV1 {

    static final String BASE_PATH = "/api/v1/platform/companies";

    private final CompanyOnboardingService onboardingService;
    private final PlatformCompanyQueryService queryService;
    private final PlatformCompanyResponses responses;

    PlatformCompanyControllerV1(CompanyOnboardingService onboardingService, PlatformCompanyQueryService queryService,
            PlatformCompanyResponses responses) {
        this.onboardingService = onboardingService;
        this.queryService = queryService;
        this.responses = responses;
    }

    @GetMapping
    PageResponse<CompanySummaryV1> list(@RequestParam(required = false) SubscriptionStatus status,
            @RequestParam(required = false) String q,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = queryService.list(new PlatformCompanyFilter(status, q), pageable);
        return PageResponse.from(page, CompanySummaryV1::from);
    }

    @PostMapping
    ResponseEntity<CompanyDetailV1> create(@Valid @RequestBody CreateCompanyRequestV1 body) {
        var platformAdminId = TenantContext.userId().orElseThrow();
        var companyId = onboardingService.onboard(body.toOnboarding(), platformAdminId);
        var detail = responses.detail(companyId);
        return ResponseEntity.created(URI.create(BASE_PATH + "/" + companyId)).headers(detail.getHeaders())
                .body(detail.getBody());
    }

    @GetMapping("/{id}")
    ResponseEntity<CompanyDetailV1> detail(@PathVariable UUID id) {
        return responses.detail(id);
    }
}
