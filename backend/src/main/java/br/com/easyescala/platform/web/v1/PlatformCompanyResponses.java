package br.com.easyescala.platform.web.v1;

import br.com.easyescala.platform.service.PlatformCompanyQueryService;
import br.com.easyescala.shared.error.NotFoundException;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
class PlatformCompanyResponses {

    private final PlatformCompanyQueryService queryService;

    PlatformCompanyResponses(PlatformCompanyQueryService queryService) {
        this.queryService = queryService;
    }

    ResponseEntity<CompanyDetailV1> detail(UUID companyId) {
        var company = queryService.find(companyId).orElseThrow(NotFoundException::new);
        var response = ResponseEntity.ok();
        company.subscription()
                .ifPresent(subscription -> response.eTag(SubscriptionEntityTag.format(subscription.version())));
        return response.body(CompanyDetailV1.from(company));
    }
}
