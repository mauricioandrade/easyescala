package br.com.easyescala.company;

import br.com.easyescala.company.data.CompanyRepository;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompanyDirectory {

    private static final String WILDCARD = "%";
    private static final String NON_CNPJ_CHARACTERS = "[^0-9A-Z]";

    private final CompanyRepository companies;

    CompanyDirectory(CompanyRepository companies) {
        this.companies = companies;
    }

    public Optional<CompanySummary> findSummary(UUID companyId) {
        return companies.findById(companyId).map(CompanySummary::from);
    }

    public Optional<String> findName(UUID companyId) {
        return findSummary(companyId)
                .map(summary -> summary.tradeName() != null ? summary.tradeName() : summary.legalName());
    }

    public Page<CompanySummary> search(CompanySearch search, Pageable pageable) {
        var text = search.text() == null ? "" : search.text().strip();
        var textPattern = contains(text.toLowerCase(Locale.ROOT));
        var cnpjText = text.toUpperCase(Locale.ROOT).replaceAll(NON_CNPJ_CHARACTERS, "");
        var cnpjPattern = cnpjText.isEmpty() ? textPattern : contains(cnpjText);
        if (search.restrictTo().isEmpty()) {
            return companies.search(textPattern, cnpjPattern, pageable).map(CompanySummary::from);
        }
        var ids = search.restrictTo().get();
        if (ids.isEmpty()) {
            return Page.empty(pageable);
        }
        return companies.searchWithin(ids, textPattern, cnpjPattern, pageable).map(CompanySummary::from);
    }

    private static String contains(String value) {
        return WILDCARD + value.replace(WILDCARD, "\\%").replace("_", "\\_") + WILDCARD;
    }
}
