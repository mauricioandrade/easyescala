package br.com.easyescala.support;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.test.web.servlet.MvcResult;

public final class KnownWarningApi {

    public static final String REASON = "acordo entre os frentistas";
    private static final String BASE_PATH = "/api/v1/known-warnings";

    private KnownWarningApi() {
    }

    public static MvcResult create(ApiClient client, String ruleCode, UUID... employeeIds) throws Exception {
        return client.post(BASE_PATH, json(ruleCode, REASON, employeeIds));
    }

    public static MvcResult createWithReason(ApiClient client, String reason, UUID employeeId) throws Exception {
        return client.post(BASE_PATH, json("INTER_SHIFT_REST", reason, employeeId));
    }

    public static MvcResult list(ApiClient client, UUID departmentId) throws Exception {
        return client.get(BASE_PATH + "?departmentId=" + departmentId);
    }

    public static MvcResult revoke(ApiClient client, String id) throws Exception {
        return client.delete(BASE_PATH + "/" + id);
    }

    private static String json(String ruleCode, String reason, UUID... employeeIds) {
        var ids = Arrays.stream(employeeIds).map(id -> "\"" + id + "\"").collect(Collectors.joining(","));
        return "{\"ruleCode\":\"%s\",\"reason\":\"%s\",\"employeeIds\":[%s]}".formatted(ruleCode, reason, ids);
    }
}
