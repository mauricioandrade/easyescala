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

    public static MvcResult publish(ApiClient client, String schedulePath, String etag, List<String> acknowledged)
            throws Exception {
        var keys = acknowledged.stream().map(key -> "\"" + key + "\"").collect(Collectors.joining(","));
        var headers = new HttpHeaders();
        headers.setIfMatch(etag);
        return client.post(schedulePath + "/publish", "{\"acknowledged\":[" + keys + "]}", headers);
    }

    public static MvcResult edit(ApiClient client, String schedulePath, String etag, String... changes)
            throws Exception {
        var headers = new HttpHeaders();
        if (etag != null) {
            headers.setIfMatch(etag);
        }
        return client.patch(schedulePath + "/days", "{\"changes\":[" + String.join(",", changes) + "]}", headers);
    }

    public static String off(UUID employeeId, String date, String kind) {
        return "{\"employeeId\":\"%s\",\"date\":\"%s\",\"kind\":\"%s\"}".formatted(employeeId, date, kind);
    }

    public static String work(UUID employeeId, String date, String shiftId) {
        return "{\"employeeId\":\"%s\",\"date\":\"%s\",\"kind\":\"WORK\",\"shiftId\":\"%s\"}"
                .formatted(employeeId, date, shiftId);
    }

    public static String workWithBreak(String work, String breakStart) {
        return work.replace("}", ",\"breakStart\":\"" + breakStart + "\"}");
    }

    public static boolean previousMonthScheduled(MvcResult grid) throws Exception {
        return Json.<Boolean>read(grid, "$.previousMonthScheduled");
    }

    public static <T> List<T> cells(MvcResult grid, UUID employeeId, String field) {
        return Json.read(grid, "$.rows[?(@.employeeId == '%s')].cells[*].%s".formatted(employeeId, field));
    }

    public static <T> List<T> violations(MvcResult grid, String code, String field) {
        return Json.read(grid, "$.violations[?(@.code == '%s')].%s".formatted(code, field));
    }
}
