package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.company.DepartmentView;
import java.util.UUID;

public record DepartmentRefV1(UUID id, String name, UUID establishmentId, String establishmentName) {

    static DepartmentRefV1 from(DepartmentView view) {
        return view == null ? null
                : new DepartmentRefV1(view.id(), view.name(), view.establishmentId(), view.establishmentName());
    }
}
