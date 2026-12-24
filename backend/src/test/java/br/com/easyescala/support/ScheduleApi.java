package br.com.easyescala.support;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

public final class ScheduleApi {

    private ScheduleApi() {
    }

    public static String path(UUID departmentId, String month) {
        return "/api/v1/schedules/" + departmentId + "/" + month;
    }

    public static MvcResult get(ApiClient client, UUID departmentId, String month) throws Exception {
        return client.get(path(departmentId, month));
    }

    public static MvcResult generate(ApiClient client, UUID departmentId, String month) throws Exception {
        return client.post(path(departmentId, month) + "/generate", "");
    }

    public static MvcResult regenerate(ApiClient client, String schedulePath, String etag, UUID... employeeIds)
            throws Exception {
        var ids = Arrays.stream(employeeIds).map(id -> "\"" + id + "\"").collect(Collectors.joining(","));
        var headers = new HttpHeaders();
        if (etag != null) {
            headers.setIfMatch(etag);
        }
        return client.post(schedulePath + "/regenerate", "{\"employeeIds\":[" + ids + "]}", headers);
    }

    public static <T> List<T> cells(MvcResult grid, UUID employeeId, String field) {
        return Json.read(grid, "$.rows[?(@.employeeId == '%s')].cells[*].%s".formatted(employeeId, field));
    }

    public static <T> List<T> violations(MvcResult grid, String code, String field) {
        return Json.read(grid, "$.violations[?(@.code == '%s')].%s".formatted(code, field));
    }
}
