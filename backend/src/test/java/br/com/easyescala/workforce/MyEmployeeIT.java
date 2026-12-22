package br.com.easyescala.workforce;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.Role;
import br.com.easyescala.support.ApiClient;
import br.com.easyescala.support.ApiIntegrationTest;
import br.com.easyescala.support.EmployeeApi;
import br.com.easyescala.support.IdentityFixture;
import br.com.easyescala.support.Json;
import br.com.easyescala.support.LinkedEmployees;
import br.com.easyescala.support.LinkedEmployees.LinkedEmployee;
import br.com.easyescala.support.StructureApi;
import br.com.easyescala.support.WorkforceSql;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class MyEmployeeIT extends ApiIntegrationTest {

    @Autowired
    private IdentityFixture identity;
    @Autowired
    private JdbcClient jdbcClient;

    private ApiClient admin;
    private UUID departmentId;
    private LinkedEmployee linked;
    private ApiClient employee;

    @BeforeEach
    void setUp() throws Exception {
        var adminAccount = identity.companyAdmin();
        admin = newClient();
        admin.login(adminAccount.email(), IdentityFixture.PASSWORD);
        departmentId = StructureApi.defaultDepartmentId(admin);
        var employees = new LinkedEmployees(identity, new WorkforceSql(jdbcClient), admin, adminAccount.companyId());
        linked = employees.create(Role.EMPLOYEE, departmentId);
        employee = newClient();
        employee.login(linked.email(), IdentityFixture.PASSWORD);
    }

    @Test
    void shouldReturnOnlyOwnDataWhenEmployeeReadsMyEmployee() throws Exception {
        EmployeeApi.createId(admin, EmployeeApi.NewEmployeeJson.valid(departmentId).withName("Bruno Lima"));

        var response = employee.get("/api/v1/me/employee");

        assertThat(response.getResponse().getStatus()).isEqualTo(200);
        assertThat(Json.<String>read(response, "$.name")).isEqualTo("Ana Souza");
        assertThat(Json.<String>read(response, "$.jobTitle")).isEqualTo("Frentista");
        assertThat(Json.<String>read(response, "$.status")).isEqualTo("ACTIVE");
        assertThat(Json.<String>read(response, "$.establishment.id")).isNotNull();
    }

    @Test
    void shouldReturnNotFoundWhenAdminHasNoEmployeeRecord() throws Exception {
        var response = admin.get("/api/v1/me/employee");

        assertThat(response.getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void shouldHideCompanyEmployeeRoutesFromEmployee() throws Exception {
        var otherId = EmployeeApi.createId(admin, departmentId);

        var list = employee.get("/api/v1/employees");
        var other = employee.get("/api/v1/employees/" + otherId);

        assertThat(list.getResponse().getStatus()).isEqualTo(404);
        assertThat(other.getResponse().getStatus()).isEqualTo(404);
    }
}
