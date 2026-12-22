package br.com.easyescala.support;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

public final class EmployeeApi {

    private static final String BASE_PATH = "/api/v1/employees";

    private EmployeeApi() {
    }

    public static MvcResult create(ApiClient client, NewEmployeeJson employee) throws Exception {
        return client.post(BASE_PATH, employee.toJson());
    }

    public static UUID createId(ApiClient client, UUID departmentId) throws Exception {
        return createId(client, NewEmployeeJson.valid(departmentId));
    }

    public static UUID createId(ApiClient client, NewEmployeeJson employee) throws Exception {
        return UUID.fromString(Json.read(create(client, employee), "$.id"));
    }

    public static MvcResult update(ApiClient client, UUID id, NewEmployeeJson employee, String etag)
            throws Exception {
        return client.put(BASE_PATH + "/" + id, employee.toJson(), ifMatch(etag));
    }

    public static MvcResult transfer(ApiClient client, UUID id, UUID departmentId, LocalDate start, String etag)
            throws Exception {
        var json = "{\"departmentId\":\"%s\",\"startDate\":\"%s\"}".formatted(departmentId, start);
        return client.post(BASE_PATH + "/" + id + "/transfers", json, ifMatch(etag));
    }

    public static MvcResult cancelTransfer(ApiClient client, UUID id, String etag) throws Exception {
        return client.delete(BASE_PATH + "/" + id + "/transfers/pending", ifMatch(etag));
    }

    private static HttpHeaders ifMatch(String etag) {
        var headers = new HttpHeaders();
        if (etag != null) {
            headers.setIfMatch(etag);
        }
        return headers;
    }

    public record NewEmployeeJson(String name, String cpf, String email, String jobTitle, LocalDate admissionDate,
            UUID departmentId, String weeklyHours) {

        public static NewEmployeeJson valid(UUID departmentId) {
            return new NewEmployeeJson("Ana Souza", CpfFixture.random(), null, "Frentista", LocalDate.now(),
                    departmentId, "42");
        }

        public NewEmployeeJson withName(String value) {
            return new NewEmployeeJson(value, cpf, email, jobTitle, admissionDate, departmentId, weeklyHours);
        }

        public NewEmployeeJson withCpf(String value) {
            return new NewEmployeeJson(name, value, email, jobTitle, admissionDate, departmentId, weeklyHours);
        }

        public NewEmployeeJson withEmail(String value) {
            return new NewEmployeeJson(name, cpf, value, jobTitle, admissionDate, departmentId, weeklyHours);
        }

        public NewEmployeeJson withAdmission(LocalDate value) {
            return new NewEmployeeJson(name, cpf, email, jobTitle, value, departmentId, weeklyHours);
        }

        public NewEmployeeJson withWeeklyHours(String value) {
            return new NewEmployeeJson(name, cpf, email, jobTitle, admissionDate, departmentId, value);
        }

        public NewEmployeeJson withJobTitle(String value) {
            return new NewEmployeeJson(name, cpf, email, value, admissionDate, departmentId, weeklyHours);
        }

        String toJson() {
            var emailJson = email == null ? "null" : "\"" + email + "\"";
            return """
                    {"name":"%s","cpf":"%s","email":%s,"jobTitle":"%s","admissionDate":"%s",
                    "departmentId":"%s","weeklyContractHours":%s,"unhealthy":false,"hypersufficient":false}
                    """.formatted(name, cpf, emailJson, jobTitle, admissionDate, departmentId, weeklyHours);
        }
    }
}
