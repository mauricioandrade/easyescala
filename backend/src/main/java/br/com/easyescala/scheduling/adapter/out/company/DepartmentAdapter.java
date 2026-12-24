package br.com.easyescala.scheduling.adapter.out.company;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.scheduling.application.port.out.DepartmentPort;
import br.com.easyescala.scheduling.domain.DepartmentRef;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
class DepartmentAdapter implements DepartmentPort {

    private final DepartmentDirectory directory;

    DepartmentAdapter(DepartmentDirectory directory) {
        this.directory = directory;
    }

    @Override
    public Optional<DepartmentRef> findActive(UUID companyId, UUID departmentId) {
        return directory.findActive(companyId, departmentId)
                .map(view -> new DepartmentRef(view.id(), view.name(), view.establishmentId()));
    }

    @Override
    public Map<UUID, UUID> establishmentsOf(UUID companyId, Collection<UUID> departmentIds) {
        return directory.findAnyIn(companyId, departmentIds).stream()
                .collect(Collectors.toMap(DepartmentView::id, DepartmentView::establishmentId));
    }
}
