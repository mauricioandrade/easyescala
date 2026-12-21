package br.com.easyescala.company;

import br.com.easyescala.company.data.Company;
import java.time.Instant;
import java.util.UUID;

public record CompanySummary(UUID id, String cnpj, String legalName, String tradeName, String state, String city,
        Instant createdAt) {

    static CompanySummary from(Company company) {
        return new CompanySummary(company.getId(), company.getCnpj(), company.getLegalName(), company.getTradeName(),
                company.getState(), company.getCity(), company.getCreatedAt());
    }
}
