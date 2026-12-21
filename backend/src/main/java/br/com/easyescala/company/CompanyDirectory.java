package br.com.easyescala.company;

import br.com.easyescala.company.data.CompanyRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompanyDirectory {

    private final CompanyRepository companies;

    CompanyDirectory(CompanyRepository companies) {
        this.companies = companies;
    }

    public Optional<CompanySummary> findSummary(UUID companyId) {
        return companies.findById(companyId).map(CompanySummary::from);
    }

    public Optional<String> findName(UUID companyId) {
        return findSummary(companyId).map(summary -> summary.tradeName() != null ? summary.tradeName() : summary.legalName());
    }
}
