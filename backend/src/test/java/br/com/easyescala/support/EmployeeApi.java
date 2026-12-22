package br.com.easyescala.support;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.test.web.servlet.MvcResult;

public final class EmployeeApi {

    private EmployeeApi() {
    }

    public static MvcResult create(ApiClient client, NewEmployeeJson employee) throws Exception {
        return client.post("/api/v1/employees", employee.toJson());
    }

    public static UUID createId(ApiClient client, UUID departmentId) throws Exception {
        return UUID.fromString(Json.read(create(client, NewEmployeeJson.valid(departmentId)), "$.id"));
    }

    public record NewEmployeeJson(String cpf, String email, LocalDate admissionDate, UUID departmentId,
            String weeklyHours) {

        public static NewEmployeeJson valid(UUID departmentId) {
            return new NewEmployeeJson(CpfFixture.random(), null, LocalDate.now(), departmentId, "42");
        }

        public NewEmployeeJson withCpf(String value) {
            return new NewEmployeeJson(value, email, admissionDate, departmentId, weeklyHours);
        }

        public NewEmployeeJson withEmail(String value) {
            return new NewEmployeeJson(cpf, value, admissionDate, departmentId, weeklyHours);
        }

        public NewEmployeeJson withAdmission(LocalDate value) {
            return new NewEmployeeJson(cpf, email, value, departmentId, weeklyHours);
        }

        public NewEmployeeJson withWeeklyHours(String value) {
            return new NewEmployeeJson(cpf, email, admissionDate, departmentId, value);
        }

        String toJson() {
            var emailJson = email == null ? "null" : "\"" + email + "\"";
            return """
                    {"name":"Ana Souza","cpf":"%s","email":%s,"jobTitle":"Frentista","admissionDate":"%s",
                    "departmentId":"%s","weeklyContractHours":%s,"unhealthy":false,"hypersufficient":false}
                    """.formatted(cpf, emailJson, admissionDate, departmentId, weeklyHours);
        }
    }
}
