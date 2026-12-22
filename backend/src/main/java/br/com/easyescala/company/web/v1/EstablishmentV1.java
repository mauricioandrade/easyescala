package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.service.EstablishmentDetails;
import java.util.List;
import java.util.UUID;

record EstablishmentV1(UUID id, String name, String state, String city, boolean archived,
        List<DepartmentV1> departments) {

    static EstablishmentV1 from(EstablishmentDetails details) {
        var establishment = details.establishment();
        return new EstablishmentV1(establishment.getId(), establishment.getName(), establishment.getState(),
                establishment.getCity(), establishment.isArchived(),
                details.departments().stream().map(DepartmentV1::from).toList());
    }
}
