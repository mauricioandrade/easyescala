package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.DepartmentView;
import java.util.UUID;

record DepartmentOptionV1(UUID id, String name, UUID establishmentId, String establishmentName) {

    static DepartmentOptionV1 from(DepartmentView view) {
        return new DepartmentOptionV1(view.id(), view.name(), view.establishmentId(), view.establishmentName());
    }
}
