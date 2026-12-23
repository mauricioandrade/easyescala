package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeJobTitlesIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;

    @Test
    void shouldSuggestDistinctJobTitlesOfCompany() throws Exception {
        var admin = newClient();
        admin.login(identity.companyAdmin().email(), IdentityFixture.PASSWORD);
        var pista = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Centro"), "Pista");
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withJobTitle("Frentista"));
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withJobTitle("Frentista"));
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withJobTitle("Gerente de pista"));
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withJobTitle("Caixa"));

        var response = admin.get("/api/v1/employees/job-titles?q=ISTA");

        assertThat(Json.<List<String>>read(response, "$")).containsExactly("Frentista", "Gerente de pista");
    }
}
