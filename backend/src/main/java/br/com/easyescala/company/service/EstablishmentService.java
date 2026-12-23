package br.com.easyescala.company.service;

import br.com.easyescala.company.data.DepartmentRepository;
import br.com.easyescala.company.data.Establishment;
import br.com.easyescala.company.data.EstablishmentData;
import br.com.easyescala.company.data.EstablishmentRepository;
import br.com.easyescala.shared.error.NotFoundException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstablishmentService {

    private static final UUID NO_ID = new UUID(0, 0);

    private final EstablishmentRepository establishments;
    private final DepartmentRepository departments;
    private final StructureAudit audit;
    private final Clock clock;

    EstablishmentService(EstablishmentRepository establishments, DepartmentRepository departments,
            StructureAudit audit, Clock clock) {
        this.establishments = establishments;
        this.departments = departments;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<EstablishmentDetails> list(UUID companyId, ArchiveFilter filter, Pageable pageable) {
        var page = filter == ArchiveFilter.ARCHIVED
                ? establishments.findByCompanyIdAndArchivedAtIsNotNull(companyId, pageable)
                : establishments.findByCompanyIdAndArchivedAtIsNull(companyId, pageable);
        var ids = page.getContent().stream().map(Establishment::getId).toList();
        var byEstablishment = departments.findByEstablishmentIdInOrderByName(ids);
        return page.map(establishment -> new EstablishmentDetails(establishment, byEstablishment.stream()
                .filter(department -> department.getEstablishmentId().equals(establishment.getId())).toList()));
    }

    @Transactional
    public EstablishmentDetails create(UUID companyId, EstablishmentData data) {
        ensureNameFree(companyId, data.name(), NO_ID);
        var establishment = establishments.save(new Establishment(companyId, data, clock.instant()));
        audit.record("establishment.created", companyId, establishment.getId());
        return details(establishment);
    }

    @Transactional
    public EstablishmentDetails update(UUID companyId, UUID establishmentId, EstablishmentData data) {
        var establishment = find(companyId, establishmentId);
        ensureNameFree(companyId, data.name(), establishmentId);
        establishment.update(data);
        audit.record("establishment.updated", companyId, establishmentId);
        return details(establishment);
    }

    Establishment find(UUID companyId, UUID establishmentId) {
        return establishments.findByIdAndCompanyId(establishmentId, companyId).orElseThrow(NotFoundException::new);
    }

    EstablishmentDetails details(Establishment establishment) {
        return new EstablishmentDetails(establishment,
                departments.findByEstablishmentIdInOrderByName(List.of(establishment.getId())));
    }

    private void ensureNameFree(UUID companyId, String name, UUID excludedId) {
        if (establishments.isNameTaken(companyId, name.strip(), excludedId)) {
            throw StructureErrors.establishmentNameTaken();
        }
    }
}
