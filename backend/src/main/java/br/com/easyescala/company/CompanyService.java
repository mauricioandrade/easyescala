package br.com.easyescala.company;

import br.com.easyescala.company.data.Company;
import br.com.easyescala.company.data.Company.CompanyData;
import br.com.easyescala.company.data.CompanyRepository;
import br.com.easyescala.company.data.Department;
import br.com.easyescala.company.data.DepartmentRepository;
import br.com.easyescala.company.data.Establishment;
import br.com.easyescala.company.data.EstablishmentData;
import br.com.easyescala.company.data.EstablishmentRepository;
import br.com.easyescala.shared.cnpj.CnpjValidator;
import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.tenant.TenantContext;
import java.time.Clock;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyService {

    static final String DEFAULT_ESTABLISHMENT_NAME = "Principal";
    static final String DEFAULT_DEPARTMENT_NAME = "Geral";

    private final CompanyRepository companies;
    private final EstablishmentRepository establishments;
    private final DepartmentRepository departments;
    private final Clock clock;

    CompanyService(CompanyRepository companies, EstablishmentRepository establishments,
            DepartmentRepository departments, Clock clock) {
        this.companies = companies;
        this.establishments = establishments;
        this.departments = departments;
        this.clock = clock;
    }

    @Transactional
    public CompanySummary create(NewCompany newCompany) {
        if (!TenantContext.isRlsBypassed()) {
            throw new IllegalStateException("Only the platform (system scope) can create companies");
        }
        var cnpj = validCnpj(newCompany.cnpj());
        var now = clock.instant();
        var company = companies.saveAndFlush(new Company(toData(newCompany, cnpj), now));
        var location = new EstablishmentData(DEFAULT_ESTABLISHMENT_NAME, company.getState(), company.getCity());
        var establishment = establishments.save(Establishment.createDefault(company.getId(), location, now));
        departments.save(Department.createDefault(establishment, DEFAULT_DEPARTMENT_NAME, now));
        return CompanySummary.from(company);
    }

    private String validCnpj(String rawCnpj) {
        if (!CnpjValidator.isValid(rawCnpj)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "invalid-cnpj", "CNPJ inválido.");
        }
        var cnpj = CnpjValidator.normalize(rawCnpj);
        if (companies.existsByCnpj(cnpj)) {
            throw new BusinessException(HttpStatus.CONFLICT, "cnpj-already-registered",
                    "Este CNPJ já está cadastrado.");
        }
        return cnpj;
    }

    private static CompanyData toData(NewCompany newCompany, String cnpj) {
        return new CompanyData(cnpj, newCompany.legalName().strip(), stripOrNull(newCompany.tradeName()),
                newCompany.state().strip().toUpperCase(), newCompany.city().strip());
    }

    private static String stripOrNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
