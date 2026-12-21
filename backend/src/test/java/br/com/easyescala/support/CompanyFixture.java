package br.com.easyescala.support;

import br.com.easyescala.company.CompanyService;
import br.com.easyescala.company.CompanySummary;
import br.com.easyescala.company.NewCompany;
import br.com.easyescala.shared.tenant.TenantContext;

public final class CompanyFixture {

    private CompanyFixture() {
    }

    public static NewCompany newCompany() {
        return new NewCompany(CnpjFixture.random(), "Posto Teste Ltda", "Posto Teste", "pe", "Recife");
    }

    public static CompanySummary create(CompanyService companyService) {
        return TenantContext.runAsSystem(() -> companyService.create(newCompany()));
    }
}
