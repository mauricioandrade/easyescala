package br.com.easyescala.support;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.test.web.servlet.MvcResult;

public final class PatternApi {

    public static final String BASE_PATH = "/api/v1/schedule-patterns";

    private PatternApi() {
    }

    public static String json(String name, String... shiftIdsOrNull) {
        var positions = Arrays.stream(shiftIdsOrNull).map(id -> id == null ? "null" : "\"" + id + "\"")
                .collect(Collectors.joining(","));
        return "{\"name\":\"%s\",\"twelveByThirtySix\":false,\"positions\":[%s]}".formatted(name, positions);
    }

    public static String createId(ApiClient client, String name, String... shiftIdsOrNull) throws Exception {
        return Json.read(client.post(BASE_PATH, json(name, shiftIdsOrNull)), "$.id");
    }

    public static String assignmentsPath(UUID employeeId) {
        return "/api/v1/employees/" + employeeId + "/pattern-assignments";
    }

    public static MvcResult assign(ApiClient client, UUID employeeId, Assignment assignment) throws Exception {
        return client.post(assignmentsPath(employeeId), json(assignment));
    }

    public static MvcResult preview(ApiClient client, UUID employeeId, Assignment assignment) throws Exception {
        return client.post(assignmentsPath(employeeId) + "/preview", json(assignment));
    }

    private static String json(Assignment assignment) {
        return """
                {"patternId":"%s","anchorDate":"%s","validFrom":"%s","overrides":%s}
                """.formatted(assignment.patternId(), assignment.validFrom(), assignment.validFrom(),
                assignment.overrides());
    }

    public record Assignment(String patternId, LocalDate validFrom, String overrides) {

        public static Assignment from(String patternId, LocalDate validFrom) {
            return new Assignment(patternId, validFrom, "[]");
        }
    }
}
