package br.com.easyescala.scheduling.adapter.out.company;

import br.com.easyescala.company.DepartmentDirectory;
import br.com.easyescala.company.DepartmentView;
import br.com.easyescala.scheduling.application.port.out.DepartmentPort;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class DepartmentAdapter implements DepartmentPort {

    private final DepartmentDirectory directory;

    DepartmentAdapter(DepartmentDirectory directory) {
        this.directory = directory;
    }

    @Override
    public Optional<UUID> findEstablishmentOf(UUID companyId, UUID departmentId) {
        return directory.findActive(companyId, departmentId).map(DepartmentView::establishmentId);
    }
}
