package br.com.easyescala.workforce.web.v1;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.CpfFixture;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.EmployeeApi.NewEmployeeJson;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.StructureApi;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class EmployeeSearchIT extends ApiIntegrationTest {

    private static final String LIST = "/api/v1/employees";
    private static final String NAMES = "$.content[*].name";
    private static final String MASKED_CPF = "\\*{3}\\.\\d{3}\\.\\d{3}-\\*{2}";

    @Autowired
    private IdentityFixture identity;

    private IdentityFixture.CompanyAdmin adminAccount;
    private ApiClient admin;
    private UUID centro;
    private UUID pista;
    private UUID caixa;

    @BeforeEach
    void setUp() throws Exception {
        adminAccount = identity.companyAdmin();
        admin = newClient();
        admin.login(adminAccount.email(), IdentityFixture.PASSWORD);
        centro = StructureApi.establishmentId(admin, "Centro");
        pista = StructureApi.departmentId(admin, centro, "Pista");
        caixa = StructureApi.departmentId(admin, StructureApi.establishmentId(admin, "Norte"), "Caixa");
    }

    @Test
    void shouldFindByPartOfNameIgnoringCaseWithMaskedCpf() throws Exception {
        create("Ana Souza", pista);
        create("Bruno Lima", pista);
        create("Mariana Alves", caixa);

        var response = admin.get(LIST + "?q=ANA");

        assertThat(Json.<List<String>>read(response, NAMES)).containsExactly("Ana Souza", "Mariana Alves");
        assertThat(Json.<String>read(response, "$.content[0].maskedCpf")).matches(MASKED_CPF);
        assertThat(Json.<String>read(response, "$.content[0].appAccess")).isEqualTo("NONE");
    }

    @Test
    void shouldFindByCpfDigitsTypedWithPunctuation() throws Exception {
        var cpf = CpfFixture.random();
        EmployeeApi.create(admin, NewEmployeeJson.valid(pista).withName("Carlos Dias").withCpf(cpf));
        create("Ana Souza", pista);

        var response = admin.get(LIST + "?q=" + cpf.substring(0, 3) + "." + cpf.substring(3, 6));

        assertThat(Json.<List<String>>read(response, NAMES)).containsExactly("Carlos Dias");
    }

    @Test
    void shouldFilterByDepartmentAndEstablishment() throws Exception {
        create("Ana Souza", pista);
        create("Bruno Lima", caixa);

        var byDepartment = admin.get(LIST + "?departmentId=" + caixa);
        var byEstablishment = admin.get(LIST + "?establishmentId=" + centro);

        assertThat(Json.<List<String>>read(byDepartment, NAMES)).containsExactly("Bruno Lima");
        assertThat(Json.<List<String>>read(byEstablishment, NAMES)).containsExactly("Ana Souza");
        assertThat(Json.<String>read(byEstablishment, "$.content[0].establishment.name")).isEqualTo("Centro");
    }

    private UUID create(String name, UUID departmentId) throws Exception {
        return EmployeeApi.createId(admin, NewEmployeeJson.valid(departmentId).withName(name));
    }
}
